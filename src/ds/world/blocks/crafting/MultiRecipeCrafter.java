package ds.world.blocks.crafting;

import arc.Core;
import arc.audio.Sound;
import arc.func.Func;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.Button;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Table;
import arc.struct.EnumSet;
import arc.struct.Seq;
import arc.util.Eachable;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.world.modules.BaseRecipe;
import ds.world.meta.DSStats;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.core.UI;
import mindustry.entities.Effect;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Sounds;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.type.LiquidStack;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.consumers.Consume;
import mindustry.world.consumers.ConsumePowerDynamic;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;
import mindustry.world.meta.BlockFlag;

public class MultiRecipeCrafter extends Block {

    //Standard block drawer (can be overwritten by Recipes)
    public DrawBlock drawer = new DrawDefault();
    //Recipes
    public Seq<BaseRecipe> recipes = new Seq<>();
    public Effect craftEffect = Fx.none;
    public Effect updateEffect = Fx.smeltsmoke;
    public float updateEffectChance = 0.01f;
    public float warmupSpeed = 0.019f;
    public boolean recipesUniqueDrawers = false;
    public int[] liquidOutputDirections = {-1};
    public Sound recipeChangeSound = Sounds.blockRotate;
    public Effect recipeChangeEffect = Fx.placeBlock;


    public MultiRecipeCrafter(String name) {
        super(name);
        configurable = true;
        update = true;
        solid = true;
        hasItems = true;
        sync = true;
        flags = EnumSet.of(BlockFlag.factory);
        copyConfig = true;
        saveConfig = true;
        config(Integer.class, MultiRecipeCrafterBuild::setRecipe);
    }

    //Adding recipes for recipes array :/
    public void addRecipes(BaseRecipe...r){
        recipes.add(r);
    }

    public void addRecipesNonRequire(Boolean unlocked, BaseRecipe...r){
        for(BaseRecipe recipe : r){
            recipe.needDoUnlock = false;
        }
        recipes.add(r);
    }

    //Bars
    @Override
    public void setBars(){
        super.setBars();
        removeBar("items");
        removeBar("liquid");
        removeBar("liquids");
        removeBar("power");

        addBar("liquid", b -> null);

        addBar("power", (MultiRecipeCrafterBuild b) -> {
            if (b.getCurRecipe() == null || !(b.getCurRecipe().powerUse > 0) || consPower == null) {
                return null;
            }

            return new Bar(
                    consPower.buffered ? Core.bundle.format("bar.poweramount", Float.isNaN(b.power.status * consPower.capacity) ? "<ERROR>" : UI.formatAmount((int) (b.power.status * consPower.capacity))) :
                            "bar.power",
                    Pal.powerBar,
                    () -> b.power.status
            );
        });
    }

    @Override
    public void init(){
        for(BaseRecipe r : recipes){
            r.apply(this);
            if(r.powerUse > 0) hasPower = true;
        }
        for(BaseRecipe r : recipes) r.initRecipe();

        //Dynamic consumer for recipes (from Carpe Diem)
        consume(new Consume(){

            @Override
            public void apply(Block block) {
                boolean[] prevItemFilter = block.itemFilter;
                boolean[] prevLiquidFilter = block.liquidFilter;

                for (BaseRecipe recipe : recipes) {
                    block.itemFilter = new boolean[Vars.content.items().size];
                    block.liquidFilter = new boolean[Vars.content.liquids().size];

                    for (Consume consume : recipe.consumers) {
                        consume.apply(block);
                    }

                    recipe.itemFilter = block.itemFilter;
                    recipe.liquidFilter = block.liquidFilter;
                }

                block.itemFilter = prevItemFilter;
                block.liquidFilter = prevLiquidFilter;
            }

            @Override
            public void trigger(Building build) {
                if (build instanceof MultiRecipeCrafterBuild crafter && crafter.getCurRecipe() != null) {
                    for (Consume consume : crafter.getCurRecipe().consumers) {
                        consume.trigger(crafter);
                    }
                }
            }

            @Override
            public float efficiency(Building build) {
                if (build instanceof MultiRecipeCrafterBuild crafter && crafter.getCurRecipe() != null) {
                    float minEfficiency = 1f;

                    for (Consume consume : crafter.getCurRecipe().consumers) {
                        minEfficiency = Math.min(minEfficiency, consume.efficiency(crafter));
                    }

                    return minEfficiency;
                } else {
                    return 0f;
                }
            }

            @Override
            public void build(Building build, Table table) {
                BaseRecipe[] current = {null};

                table.table(cont -> {
                    table.update(() -> {
                        if (build instanceof MultiRecipeCrafterBuild crafter) {
                            BaseRecipe recipe = crafter.getCurRecipe();
                            if (current[0] != recipe) {
                                current[0] = recipe;
                                rebuild(build, cont, current[0]);
                            }
                        }
                    });

                    rebuild(build, cont, current[0]);
                });
            }

            public void rebuild(Building build, Table table, BaseRecipe recipe) {
                table.clear();

                if (recipe != null) {
                    for (Consume consume : recipe.consumers) {
                        consume.build(build, table);
                    }
                }
            }
        });

        if (hasPower) {
            consume(new ConsumePowerDynamic(build ->
                    ((MultiRecipeCrafterBuild) build).getCurRecipe() == null ? 0f : ((MultiRecipeCrafterBuild) build).getCurRecipe().powerUse) {
                @Override
                public float efficiency(Building build) {
                    MultiRecipeCrafterBuild multiCrafterBuild = (MultiRecipeCrafterBuild) build;
                    if (multiCrafterBuild.getCurRecipe() == null || multiCrafterBuild.getCurRecipe().powerUse <= 0f) {
                        return 1f;
                    }
                    return super.efficiency(build);
                }
            });
        }

        super.init();
    }

    @Override
    public void setStats() {
        super.setStats();

        stats.add(DSStats.recipes, table -> {
            table.row();
            for (BaseRecipe recipe : recipes) {
                recipe.display(table);
                table.row();
            }
        });
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        drawer.drawPlan(this, plan, list);
    }

    @Override
    public void getRegionsToOutline(Seq<TextureRegion> out) {
        drawer.getRegionsToOutline(this, out);
    }

    @Override
    public TextureRegion[] icons() {
        return drawer.finalIcons(this);
    }


    @Override
    public void load() {
        super.load();

        drawer.load(this);
        for(BaseRecipe r : recipes){
            if(r.uniqueDrawer != null) r.uniqueDrawer.load(this);
        }
    }

    public class MultiRecipeCrafterBuild extends Building{
        public int recipeIDX = 0;
        public float progress = 0;
        public float totalProgress = 0;
        public float warmup = 0;

        //if a recipe has a unique drawer, draw this drawer
        @Override
        public void draw(){
            BaseRecipe r = getCurRecipe();
            if(!recipesUniqueDrawers || r == null || r.uniqueDrawer == null){
                drawer.draw(this);
            }else{
                r.uniqueDrawer.draw(this);
            }
        }


        @Override
        public float efficiencyScale() {
            float multiplier = 1f;

            for (Consume consume : consumers) {
                multiplier *= consume.efficiencyMultiplier(this);
            }
            return multiplier;
        }

        //Getting current recipe from current recipe index.
        public BaseRecipe getCurRecipe(){
            if (recipeIDX < 0 || recipeIDX >= recipes.size) {
                return null;
            }
            BaseRecipe recipe = recipes.get(recipeIDX);
            return recipe != null && recipe.recipeIsValid() ? recipe : null;
        }

        //Setting new recipe by index
        public void setRecipe(int idx){
            if(idx < 0 || idx >= recipes.size) return;
            BaseRecipe recipe = recipes.get(idx);
            if(recipe != null && recipe.recipeIsValid()) {
                recipeChangeSound.at(x, y);
                recipeChangeEffect.at(x, y, size);
                progress = 0;
                totalProgress = 0;
                warmup = 0;
                recipeIDX = idx;
            }
        }

        //Craft progress
        @Override
        public void updateTile(){
            BaseRecipe recipe = getCurRecipe();
            if(recipe != null){
                if(efficiency > 0){
                    progress += getProgressIncrease(recipe.craftTime);
                    warmup = Mathf.approachDelta(warmup, warmupTarget(), warmupSpeed);

                    recipe.update(this);

                    if (wasVisible && Mathf.chanceDelta(updateEffectChance)) {
                        updateEffect.at(x + Mathf.range(block.size * 4f), y + Mathf.range(block.size * 4));
                    }

                }

                totalProgress += warmup * Time.delta;

                if (progress >= 1f) {
                    craft();
                }

                dumpOutputs(recipe);
            }
            if (items != null) {
                if (timer(timerDump, dumpTime / timeScale)) {
                    dump();
                }
            }
        }

        //Craft itself
        public void craft() {
            BaseRecipe recipe = getCurRecipe();
            consume();

            if (recipe != null) {
                recipe.craft(this);
            }

            if (wasVisible) {
                craftEffect.at(x, y);
            }

            progress %= 1f;
        }

        //Output progress
        public void dumpOutputs(BaseRecipe r) {
            if (r != null) {
                r.dumpOutputs(this);
                if (timer(timerDump, dumpTime / timeScale)) {
                    r.dumpTimedOutputs(this);
                }
                if(r.liquidOutput != null){
                    for(int i = 0; i < r.liquidOutput.length; i++){
                        int dir = liquidOutputDirections.length > i ? liquidOutputDirections[i] : -1;
                        dumpLiquid(r.liquidOutput[i].liquid, 2f, dir);
                    }
                }
            }
        }

        //Checking block fullness
        @Override
        public boolean shouldConsume() {
            BaseRecipe currentRecipe = getCurRecipe();
            return currentRecipe != null && currentRecipe.shouldConsume(this);
        }

        //Checking input item & liquid
        @Override
        public boolean acceptItem(Building source, Item item) {
            if (!hasItems) return false;

            BaseRecipe currentRecipe = getCurRecipe();
            boolean recipeConsumes = false;

            if (currentRecipe != null) {
                recipeConsumes = currentRecipe.consumesItem(item);
            }
            return (consumesItem(item) || recipeConsumes) && items.get(item) < getMaximumAccepted(item);
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            if (!hasLiquids) return false;
            if(liquidCapacity <= 0f || liquids.get(liquid) >= liquidCapacity) return false;

            BaseRecipe currentRecipe = getCurRecipe();
            boolean recipeConsumes = false;

            if (configurable) {
                if (currentRecipe != null) {
                    recipeConsumes = currentRecipe.consumesLiquid(liquid);
                }
            } else {
                for (BaseRecipe recipe : recipes) {
                    if (recipe.consumesLiquid(liquid)) {
                        recipeConsumes = true;
                        break;
                    }
                }
            }

            return (consumesLiquid(liquid) || recipeConsumes);
        }

        //Need to drawers
        @Override
        public float totalProgress() {
            return totalProgress;
        }

        //Need to drawers
        @Override
        public float warmup(){
            return warmup;
        }

        //Need to drawers
        @Override
        public float progress(){
            return Mathf.clamp(progress);
        }

        //Constant
        public float warmupTarget(){
            return 1f;
        }

        //Ambient sound.......
        @Override
        public boolean shouldAmbientSound(){
            return efficiency > 0;
        }

        //Buttons when pressed etc.
        @Override
        public void buildConfiguration(Table table){
            int index = 0;
            Table buttonTable = new Table();
            buttonTable.top();
            buttonTable.defaults().growX();
            ButtonGroup<Button> group = new ButtonGroup<>();
            group.setMinCheckCount(0);
            group.setMaxCheckCount(1);
            for(BaseRecipe r : recipes){
                Button b = new Button(Styles.clearTogglei);
                group.add(b);
                Table content = new Table();
                content.top();

                Table recipeTable = new Table();
                recipeTable.top();
                if(!r.recipeIsValid()){
                    recipeTable.image(Icon.lock).pad(4).fill().grow();
                    content.add(recipeTable).pad(4).grow();

                }else {
                    recipeTable.table(input -> {
                        addRecipeResources(input, r);
                        if(r.powerUse > 0){
                            input.row();
                            input.table(
                                power -> {
                                    power.image(Icon.power).size(30f).pad(3f).color(Pal.accent);
                                    power.add(Strings.autoFixed(r.powerUse * 60, 3) + "/s").fontScale(0.82f);
                                }
                            ).left();
                        }
                    }).pad(6f).left().top();

                    recipeTable.table(arr->{
                        arr.image(Icon.right).center().top();
                        arr.row();
                        arr.image(Icon.crafting).size(20).pad(8).top();
                        arr.row();
                        arr.add(Strings.autoFixed(r.craftTime / 60, 3) + Core.bundle.get("unit.seconds")).fontScale(0.75f).color(Pal.accent).top().pad(2);
                    }).center().top().pad(4f).growX();

                    recipeTable.table(output -> {
                        output.top().right();
                        addOutputResources(output, r);
                    }).right().pad(4f).top();
                    content.add(recipeTable).growX();
                    final int finalIndex = index;
                    b.changed(() -> {
                        configure(finalIndex);
                        deselect();
                    });
                    b.setChecked(recipeIDX == finalIndex);

                }
                b.setDisabled(!r.recipeIsValid());
                b.add(content).pad(2f).growX();
                buttonTable.add(b).pad(1f).growX();
                buttonTable.row();
                index++;
            }


            table.table(panel -> {
                ScrollPane scroll = new ScrollPane(buttonTable, Styles.smallPane);
                scroll.setScrollingDisabled(true, false);
                scroll.setFadeScrollBars(false);
                scroll.setOverscroll(false, false);


                panel.add(scroll).growX().maxHeight(400f);
            }).pad(2f);
        }

        @Override
        public void displayBars(Table table) {
            Table bars = new Table();
            BaseRecipe[] displayedRecipe = {getCurRecipe()};

            table.add(bars).growX().row();
            rebuildBars(bars, displayedRecipe[0]);
            bars.update(() -> {
                BaseRecipe recipe = getCurRecipe();
                if(displayedRecipe[0] != recipe){
                    displayedRecipe[0] = recipe;
                    rebuildBars(bars, recipe);
                }
            });
        }

        private void rebuildBars(Table table, BaseRecipe recipe) {
            table.clearChildren();
            Func<Building, Bar> liquidBarPosition = barMap.get("liquid");
            boolean liquidBarsAdded = false;

            for(Func<Building, Bar> bar : block.listBars()){
                if(bar == liquidBarPosition){
                    if(recipe != null && recipe.hasLiquids()){
                        addRecipeLiquidBars(table, recipe);
                        liquidBarsAdded = true;
                    }
                    continue;
                }

                Bar result = bar.get(this);
                if(result != null){
                    table.add(result).growX();
                    table.row();
                    table.row();
                }
            }

            if(!liquidBarsAdded && recipe != null && recipe.hasLiquids()){
                addRecipeLiquidBars(table, recipe);
            }
        }

        private void addRecipeLiquidBars(Table table, BaseRecipe recipe) {
            Seq<Liquid> shownLiquids = new Seq<>();
            if(recipe.liquidInput != null){
                for(LiquidStack stack : recipe.liquidInput){
                    if(stack != null && stack.liquid != null && !shownLiquids.contains(stack.liquid)){
                        shownLiquids.add(stack.liquid);
                        addLiquidBar(table, stack.liquid);
                    }
                }
            }
            if(recipe.liquidOutput != null){
                for(LiquidStack stack : recipe.liquidOutput){
                    if(stack != null && stack.liquid != null && !shownLiquids.contains(stack.liquid)){
                        shownLiquids.add(stack.liquid);
                        addLiquidBar(table, stack.liquid);
                    }
                }
            }
        }

        private void addLiquidBar(Table table, Liquid liquid) {
            Bar liquidBar = new Bar(
                    () -> liquid.localizedName,
                    liquid::barColor,
                    () -> block.liquidCapacity > 0f ? Mathf.clamp(liquids.get(liquid) / block.liquidCapacity) : 0f
            );

            table.add(liquidBar).growX();
            table.row();
            table.row();
        }
        //Interface functions...
        private void addRecipeResources(Table table, BaseRecipe recipe){
            table.table(inp -> {
                int count = 0;
                if(recipe.itemInput != null){
                    for(ItemStack input : recipe.itemInput){
                        if(input == null || input.item == null) continue;
                        addResourceElement(inp, input.item.uiIcon,
                                Strings.autoFixed(input.amount / (recipe.craftTime / 60), 2) + "/s", false);
                        if(++count % 3 == 0) inp.row();
                    }
                }
                if(recipe.liquidInput != null){
                    for(LiquidStack liquid : recipe.liquidInput){
                        if(liquid == null || liquid.liquid == null) continue;
                        addResourceElement(inp, liquid.liquid.uiIcon,
                                Strings.autoFixed(liquid.amount * 60, 2) + "/s", false);
                        if(++count % 3 == 0) inp.row();
                    }
                }
            }).pad(4).grow().left();
        }
        private void addOutputResources(Table table, BaseRecipe recipe){
            table.table(out-> {
                int count = 0;
                if(recipe.itemOutput != null){
                    for(ItemStack output : recipe.itemOutput){
                        if(output == null || output.item == null) continue;
                        addResourceElement(out, output.item.uiIcon,
                                Strings.autoFixed(output.amount / (recipe.craftTime / 60), 2) + "/s", true);
                        if(++count % 3 == 0) out.row();
                    }
                }
                if(recipe.liquidOutput != null){
                    for(LiquidStack liquid : recipe.liquidOutput){
                        if(liquid == null || liquid.liquid == null) continue;
                        addResourceElement(out, liquid.liquid.uiIcon,
                                Strings.autoFixed(liquid.amount * 60, 2) + "/s", true);
                        if(++count % 3 == 0) out.row();
                    }
                }
            }).pad(4).grow().right();
        }

        private void addResourceElement(Table table, TextureRegion icon, String text, boolean isOutput){
            table.table(element -> {
                element.left();
                element.image(icon).size(30f).fontScale(0.9f);
                element.row();
                element.add(text).color(isOutput ? Pal.heal : Pal.accent);
                element.left();
            }).pad(4).left();
        }

        @Override
        public Object config(){
            return recipeIDX;
        }


        //Saving and load functions
        @Override
        public void write(Writes write) {
            super.write(write);

            write.i(recipeIDX);
            write.f(progress);

        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);

            recipeIDX = read.i();
            progress = read.f();
        }

    }
}
