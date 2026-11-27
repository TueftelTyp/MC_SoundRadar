package de.tuefteltyp.soundradar;

import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

final class SoundCatalog extends Screen {
 private final Screen parent;
 private final Config config;
 private final Map<String,Map<String,List<String>>> groups=new TreeMap<>();
 private final Set<String> expanded=new HashSet<>();
 private final List<Row> rows=new ArrayList<>();
 private final List<Button> names=new ArrayList<>(), toggles=new ArrayList<>();
 private String query="";
 private int offset=0;
 private boolean creatures=true;
 private static final List<String> ORDER=List.of("hostile","passive","neutral_mobs","entities","players","projectiles","blocks","items","fluids","weather","ambient","music","ui","mods","other");
 private static final Set<String> CREATURES=Set.of("hostile","passive","neutral_mobs","entities");
 private static final Set<String> PASSIVE=Set.of("allay","armadillo","axolotl","bat","camel","cat","chicken","cod","cow","donkey","frog","glow_squid","happy_ghast","horse","mooshroom","mule","ocelot","parrot","pig","puffer_fish","rabbit","salmon","sheep","sniffer","snow_golem","squid","strider","tadpole","tropical_fish","turtle","villager","wandering_trader","fox","copper_golem","nautilus","zombie_nautilus");
 private record Row(String key,Component label,List<String> ids,int depth,boolean leaf){}
 private static final Set<String> HOSTILE=Set.of("zombie","zombie_villager","husk","drowned","skeleton","stray","bogged","creeper","spider","cave_spider","slime","magma_cube","warden","wither","wither_skeleton","ghast","blaze","breeze","phantom","ender_dragon","silverfish","endermite","pillager","vindicator","evoker","vex","ravager","guardian","elder_guardian","hoglin","zoglin","piglin_brute","shulker","witch","skeleton_horse","zombie_horse","illusioner","creaking","parched");
 private static final Set<String> NEUTRAL=Set.of("enderman","bee","wolf","piglin","zombified_piglin","polar_bear","llama","trader_llama","goat","dolphin","panda","iron_golem");
 private static final Set<String> PROJECTILE=Set.of("arrow","spectral_arrow","snowball","egg","fireball","small_fireball","dragon_fireball","wither_skull","trident","wind_charge","breeze_wind_charge","experience_bottle","ender_pearl","shulker_bullet","firework_rocket","fishing_bobber");
 SoundCatalog(Screen parent,Config config){super(tr("catalog"));this.parent=parent;this.config=config;
  for(var key:BuiltInRegistries.SOUND_EVENT.keySet()){
   String id=key.toString();String path=key.getPath();String[] p=path.split("\\.");String source=p.length>1?p[1]:p[0];String category;
   if(!key.getNamespace().equals("minecraft")){category="mods";source=key.getNamespace();}
   else if(p[0].equals("entity")){category=source.equals("player")?"players":PROJECTILE.contains(source)?"projectiles":HOSTILE.contains(source)?"hostile":NEUTRAL.contains(source)?"neutral_mobs":PASSIVE.contains(source)?"passive":"entities";}
   else category=switch(p[0]){case "block"->Set.of("water","lava","bubble_column").contains(source)?"fluids":"blocks";case "item"->"items";case "weather"->"weather";case "ambient"->"ambient";case "music","music_disc"->"music";case "ui"->"ui";default->"other";};
   groups.computeIfAbsent(category,k->new TreeMap<>()).computeIfAbsent(source,k->new ArrayList<>()).add(id);
  }
  groups.values().forEach(m->m.values().forEach(Collections::sort));
 }
 private static Component tr(String k){return Component.translatable("soundradar."+k);}
 private Component translated(String key){Component c=Component.translatable(key);return c.getString().equals(key)?null:c;}
 private Component sourceName(String category,String source){
  if(category.equals("mods"))return Component.literal(source);
  for(String key:List.of("soundradar.source."+source,"entity.minecraft."+source,"block.minecraft."+source,"item.minecraft."+source)){Component c=translated(key);if(c!=null)return c;}
  return Component.literal(source.replace('_',' '));
 }
 private Component soundName(String id){String path=id.substring(id.indexOf(':')+1);String[] parts=path.split("\\.");
  if(id.startsWith("minecraft:")){Component c=translated("subtitles."+path);if(c!=null)return c;
   if(parts.length>=3){String action=String.join("_",Arrays.copyOfRange(parts,2,parts.length));c=translated("soundradar.action."+action);if(c!=null)return c;}
  }
  return Component.literal(id);
 }
 private Comparator<String> localizedOrder(java.util.function.Function<String,Component> label){return Comparator.comparing((String key)->label.apply(key).getString(),java.text.Collator.getInstance()).thenComparing(Comparator.naturalOrder());}
 private boolean matches(String id,Component source,Component category){String q=query.toLowerCase(Locale.ROOT);return id.toLowerCase(Locale.ROOT).contains(q)||soundName(id).getString().toLowerCase(Locale.ROOT).contains(q)||source.getString().toLowerCase(Locale.ROOT).contains(q)||category.getString().toLowerCase(Locale.ROOT).contains(q);}
 private void rebuildRows(){rows.clear();for(String category:ORDER){if(CREATURES.contains(category)!=creatures&&query.isBlank())continue;var sources=groups.get(category);if(sources==null)continue;var cat=Map.entry(category,sources);
  Component label=tr("group."+cat.getKey());List<Row> children=new ArrayList<>();List<String> all=new ArrayList<>();
  for(String source:cat.getValue().keySet().stream().sorted(localizedOrder(k->sourceName(category,k))).toList()){var src=Map.entry(source,cat.getValue().get(source));Component name=sourceName(cat.getKey(),src.getKey());List<String> found=src.getValue().stream().filter(id->matches(id,name,label)).sorted(localizedOrder(this::soundName)).toList();if(found.isEmpty())continue;all.addAll(src.getValue());String key=cat.getKey()+"/"+src.getKey();children.add(new Row(key,name,src.getValue(),1,false));if(!query.isBlank()||expanded.contains(key))for(String id:found)children.add(new Row(id,soundName(id),List.of(id),2,true));}
  if(children.isEmpty())continue;rows.add(new Row(cat.getKey(),label,cat.getValue().values().stream().flatMap(Collection::stream).toList(),0,false));if(!query.isBlank()||expanded.contains(cat.getKey()))rows.addAll(children);
 }refresh();}
 private int left(){return Math.max(6,(width-560)/2);}
 private int panel(){return width-2*left();}
 private int count(){return Math.max(0,(height-128)/22);}
 @Override protected void init(){names.clear();toggles.clear();int x=left(),w=panel();
  EditBox search=new EditBox(font,x,26,w,20,tr("search"));search.setMaxLength(256);search.setValue(query);search.setHint(tr("search"));addRenderableWidget(search);search.setResponder(v->{query=v;offset=0;rebuildRows();});
  addRenderableWidget(Button.builder(tr("allOn"),b->{config.disabledSounds.clear();refresh();}).bounds(x,49,w/2-1,20).build());
  addRenderableWidget(Button.builder(tr("allOff"),b->{groups.values().forEach(m->m.values().forEach(config.disabledSounds::addAll));refresh();}).bounds(x+w/2+1,49,w-w/2-1,20).build());
  addRenderableWidget(Button.builder(tr("tab.creatures"),b->{creatures=true;query="";offset=0;expanded.clear();rebuildWidgets();}).bounds(x,72,w/2-1,20).build()).active=!creatures||!query.isBlank();
  addRenderableWidget(Button.builder(tr("tab.other"),b->{creatures=false;query="";offset=0;expanded.clear();rebuildWidgets();}).bounds(x+w/2+1,72,w-w/2-1,20).build()).active=creatures||!query.isBlank();
  for(int i=0;i<count();i++){final int n=i;int y=96+i*22;names.add(addRenderableWidget(Button.builder(Component.empty(),b->{if(offset+n>=rows.size())return;Row r=rows.get(offset+n);if(r.leaf)toggle(r);else{if(!expanded.add(r.key))expanded.remove(r.key);rebuildRows();}}).bounds(x,y,w-58,20).build()));toggles.add(addRenderableWidget(Button.builder(Component.empty(),b->{if(offset+n<rows.size())toggle(rows.get(offset+n));}).bounds(x+w-56,y,56,20).build()));}
  addRenderableWidget(Button.builder(Component.literal("<"),b->scroll(-Math.max(1,count()))).bounds(x,height-24,34,20).build());
  addRenderableWidget(Button.builder(tr("back"),b->onClose()).bounds(x+36,height-24,w-72,20).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->scroll(Math.max(1,count()))).bounds(x+w-34,height-24,34,20).build());rebuildRows();
 }
 private void toggle(Row row){if(row.ids.stream().allMatch(id->!config.disabledSounds.contains(id)))config.disabledSounds.addAll(row.ids);else config.disabledSounds.removeAll(row.ids);refresh();}
 private void refresh(){offset=Math.clamp(offset,0,Math.max(0,rows.size()-names.size()));for(int i=0;i<names.size();i++){Button name=names.get(i),toggle=toggles.get(i);boolean visible=offset+i<rows.size();name.visible=toggle.visible=visible;name.active=toggle.active=visible;if(!visible)continue;Row r=rows.get(offset+i);long on=r.ids.stream().filter(id->!config.disabledSounds.contains(id)).count();String prefix="  ".repeat(r.depth)+(r.leaf?"  ":(expanded.contains(r.key)||!query.isBlank()?"▼ ":"▶ "));int indent=r.depth*16;name.setX(left()+indent);name.setWidth(Math.max(20,panel()-58-indent));name.setMessage(Component.literal(prefix).append(r.label).append(r.leaf?"":" ("+on+"/"+r.ids.size()+")"));name.setTooltip(Tooltip.create(r.leaf?Component.literal(r.key):tr("groupToggleHint")));toggle.setMessage(on==0?tr("no"):on==r.ids.size()?tr("yes"):tr("mixed"));toggle.setTooltip(null);}}
 private void scroll(int delta){offset+=delta;refresh();}
 @Override public boolean mouseScrolled(double x,double y,double sx,double sy){if(y>=96&&y<height-28&&sy!=0){scroll((int)Math.copySign(Math.max(1,Math.round(Math.abs(sy)*3)),-sy));return true;}return super.mouseScrolled(x,y,sx,sy);}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){super.extractRenderState(g,mx,my,delta);g.text(font,tr("catalog"),left(),10,0xffffffff,true);String status=rows.isEmpty()?"0":(offset+1)+" - "+Math.min(rows.size(),offset+names.size())+" / "+rows.size();g.text(font,status,width-left()-font.width(status),10,0xffcccccc,true);}
 @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
