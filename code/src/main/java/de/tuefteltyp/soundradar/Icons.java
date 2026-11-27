package de.tuefteltyp.soundradar;

import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Transparent, original pixel-art icons. No backing rectangle is rendered. */
final class Icons {
    private record Sprite(String[] rows, int[] colors) {}
    private static Sprite s(String rows, int... colors) { return new Sprite(rows.split("/"), colors); }
    private static final Sprite SLIME=s(".111111./12222221/12222221/12322321/12322321/12233221/12222221/.111111.",0x388329,0x83d64b,0x254b23);
    private static final Sprite MAGMA=s(".111111./12222221/12222221/12322321/12322321/12233221/12222221/.111111.",0x461e15,0x9b3520,0xffd449);
    private static final Sprite CREEPER=s(".111111./12222221/12222221/13322331/13322331/12233221/12333321/.131131.",0x36852b,0x79c94a,0x183c19);
    private static final Sprite ZOMBIE=s(".111111./12222221/12222221/13322331/12222221/12233221/12222221/.111111.",0x30622a,0x78a953,0x263828);
    private static final Sprite SKELETON=s(".111111./12222221/12222221/13322331/13322331/12233221/.232232./.222222.",0x9b9990,0xe4e2d9,0x383b3b);
    private static final Sprite WITHER=s(".111111./12222221/12222221/13322331/13322331/12233221/.232232./.222222.",0x222329,0x55545b,0xdad8cf);
    private static final Sprite ENDER=s(".111111./12222221/12222221/13322331/12222221/12222221/12222221/.111111.",0x131118,0x302d35,0xdd73ff);
    private static final Sprite SPIDER=s("1......1/.1.11.1./.122221./12333321/12333321/.122221./1.1111.1/1......1",0x392d29,0x64504a,0xe43c42);
    private static final Sprite PIG=s("11....11/12222221/12222221/12322321/12222221/12444421/12455421/.111111.",0xc66c76,0xf3a7b2,0x37272b,0xee8594,0xa64b61);
    private static final Sprite COW=s("1......1/12111121/.233332./.243342./.333333./.355553./.356653./..5555..",0xddd1b7,0x624231,0x93684d,0x252322,0xc9a29a,0x75554f);
    private static final Sprite SHEEP=s(".111111./11222211/12322321/12322321/12222221/12233221/.222222./..2222..",0xf1eee5,0xb6a08a,0x443a35);
    private static final Sprite CHICKEN=s("..1111../.111111./.121121./.111111./..3333../..3333../...44.../...44...",0xf4f1e7,0x343333,0xeeb53e,0xc93e36);
    private static final Sprite HORSE=s("1....1../11..11../.11111../.12121../.11111../.33333../.34343../..333...",0x98613f,0x252221,0xc19570,0x624739);
    private static final Sprite WOLF=s("1......1/11....11/12222221/12322321/12222221/.244442./.243342./..4444..",0x858988,0xe4e1d8,0x303132,0xb5b4ad);
    private static final Sprite CAT=s("1......1/11....11/12222221/12322321/12222221/.224422./.222222./..2222..",0xc57437,0xeeb268,0x466c32,0xd88d8d);
    private static final Sprite FOX=s("1......1/11....11/12222221/12322321/12222221/.244442./.243342./..4444..",0xb95825,0xf18d36,0x282323,0xffe6c5);
    private static final Sprite VILLAGER=s(".111111./12222221/12222221/13322331/12244221/12244221/12222221/.111111.",0x956344,0xc38c65,0x53743a,0xe0aa80);
    private static final Sprite BEE=s(".11..11./12211221/.333333./.344443./.333333./.344443./..3333../...4....",0xd6ebef,0xf6ffff,0xeab83e,0x543b26);
    private static final Sprite BAT=s("1......1/11....11/11122111/.123321./..2222../..2442../...22.../........",0x654a41,0x91695c,0x3a2928,0xd7a29b);
    private static final Sprite FISH=s("......1./..11111./.122211./12322211/12222211/.122211./..11111./......1.",0x3e9cac,0x82d9dc,0x213b47);
    private static final Sprite FOOT=s(".11...../.11...../.11...../..1...../.....11./.....11./.....11./.....1..",0xe6c79a);
    private static final Sprite DROP=s("...1..../...21.../..221.../..2221../.222221./.322221./.332221./..1111..",0x2e72bc,0x63c6ff,0xc8f1ff);
    private static final Sprite FIRE=s("...1..../..12..../..121.../.1221.../.12321../1223321./1233321./.12221..",0xb93d21,0xff8c25,0xffdf65);
    private static final Sprite BURST=s("1..1...1/.1.2..1./..2221../12233221/.233332./..23321./.1.2..1./1..1...1",0xf08032,0xffca55,0xfff2b6);
    private static final Sprite BLOCK=s("..1111../.122221./13322331/13322331/13322331/13322331/.133331./..1111..",0x796750,0xd2c1a2,0xa18d70);
    private static final Sprite NOTE=s("...1111./...1..1./...1..1./...1..1./.111111./.111111./..1..1../........",0xf4d477);
    private static final Sprite GENERIC=s("...1..../..11.1../1111..1./1111.1.1/1111.1.1/..11..1./...1.1../........",0xf4f4f4);
    private static final Map<String,Sprite> ENTITIES=Map.ofEntries(
        Map.entry("slime",SLIME),Map.entry("magma_cube",MAGMA),Map.entry("creeper",CREEPER),Map.entry("zombie",ZOMBIE),Map.entry("husk",ZOMBIE),Map.entry("drowned",ZOMBIE),Map.entry("zombie_villager",ZOMBIE),Map.entry("zombified_piglin",ZOMBIE),Map.entry("skeleton",SKELETON),Map.entry("stray",SKELETON),Map.entry("bogged",SKELETON),Map.entry("wither_skeleton",WITHER),Map.entry("wither",WITHER),Map.entry("enderman",ENDER),Map.entry("spider",SPIDER),Map.entry("cave_spider",SPIDER),Map.entry("pig",PIG),Map.entry("cow",COW),Map.entry("mooshroom",COW),Map.entry("sheep",SHEEP),Map.entry("chicken",CHICKEN),Map.entry("horse",HORSE),Map.entry("donkey",HORSE),Map.entry("mule",HORSE),Map.entry("wolf",WOLF),Map.entry("cat",CAT),Map.entry("ocelot",CAT),Map.entry("fox",FOX),Map.entry("villager",VILLAGER),Map.entry("wandering_trader",VILLAGER),Map.entry("bee",BEE),Map.entry("bat",BAT),Map.entry("cod",FISH),Map.entry("salmon",FISH),Map.entry("tropical_fish",FISH),Map.entry("puffer_fish",FISH));
    private static Sprite choose(String id,String category) {
        String path=id.substring(id.indexOf(':')+1);
        if(path.startsWith("entity.")) { int end=path.indexOf('.',7); if(end>7){Sprite entity=ENTITIES.get(path.substring(7,end));if(entity!=null)return entity;} }
        if(path.contains("step"))return FOOT;
        if(path.contains("explod")||path.contains("thunder")||path.contains("attack"))return BURST;
        if(path.contains("water")||path.contains("splash")||path.contains("swim")||path.contains("rain"))return DROP;
        if(path.contains("fire")||path.contains("lava"))return FIRE;
        if(category.equals("blocks"))return BLOCK;
        if(category.equals("records")||category.equals("music"))return NOTE;
        return GENERIC;
    }
    static void draw(GuiGraphicsExtractor g,String id,String category,int x,int y,int size,double opacity) {
        Sprite sprite=choose(id,category);int alpha=(int)(255*Math.clamp(opacity,0,1)),left=x-size/2,top=y-size/2;
        for(int j=0;j<8;j++)for(int i=0;i<8;i++) {char ch=sprite.rows[j].charAt(i);if(ch=='.')continue;int rgb=sprite.colors[ch-'1'];g.fill(left+i*size/8,top+j*size/8,left+(i+1)*size/8,top+(j+1)*size/8,(alpha<<24)|rgb);}
    }
}
