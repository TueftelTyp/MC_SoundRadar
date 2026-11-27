package de.tuefteltyp.soundradar;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
final class Settings extends Screen {
 private final Screen parent;private final Config c;private int page=0;private final List<Runnable> commits=new ArrayList<>();private final List<String> labels=new ArrayList<>();private int row;
 private int top(){return 30;}
 private int stride(){return Math.max(20,Math.min(23,(height-80)/5));}
 private int panel(){return Math.min(300,Math.max(80,width-12));}
 private int left(){return (width-panel())/2;}
 Settings(Screen parent){super(Component.literal("SoundRadar"));this.parent=parent;c=Radar.config.copy();}
 private Component tr(String k){return Component.translatable("soundradar."+k);}
 private void toggle(String k,BooleanSupplier get,Consumer<Boolean> set){int y=top()+row++*stride();addRenderableWidget(Button.builder(Component.translatable("soundradar."+k).append(": ").append(tr(get.getAsBoolean()?"yes":"no")),b->{set.accept(!get.getAsBoolean());b.setMessage(Component.translatable("soundradar."+k).append(": ").append(tr(get.getAsBoolean()?"yes":"no")));}).bounds(left(),y,panel(),20).build());labels.add("");}
 private void field(String k,String val,Consumer<String> set){int y=top()+row++*stride();labels.add(k);EditBox box=new EditBox(font,width/2+3,y,panel()/2-3,20,tr(k));box.setMaxLength(4096);box.setValue(val);addRenderableWidget(box);commits.add(()->{try{set.accept(box.getValue());}catch(RuntimeException ignored){}});}
 private void flush(){commits.forEach(Runnable::run);c.normalize();}
 private void move(int p){flush();page=p;rebuildWidgets();}
 private void number(String k,int v,IntConsumer setter){field(k,Integer.toString(v),s->setter.accept(Integer.parseInt(s)));}
 private void list(String k,List<String> l,Consumer<List<String>> setter){field(k,String.join(",",l),s->setter.accept(new ArrayList<>(Arrays.stream(s.split(",")).map(String::trim).filter(t->!t.isEmpty()).toList())));}
 @Override protected void init(){commits.clear();labels.clear();row=0;
 switch(page){case 0->{toggle("enabledByDefault",()->c.enabledByDefault,v->c.enabledByDefault=v);toggle("rememberToggleState",()->c.rememberToggleState,v->c.rememberToggleState=v);toggle("distanceBasedOpacity",()->c.distanceBasedOpacity,v->c.distanceBasedOpacity=v);toggle("distanceBasedSize",()->c.distanceBasedSize,v->c.distanceBasedSize=v);toggle("showDistance",()->c.showDistance,v->c.showDistance=v);}
 case 1->{toggle("mergeSimilarSounds",()->c.mergeSimilarSounds,v->c.mergeSimilarSounds=v);toggle("ignoreOwnSounds",()->c.ignoreOwnSounds,v->c.ignoreOwnSounds=v);toggle("showWhileGuiOpen",()->c.showWhileGuiOpen,v->c.showWhileGuiOpen=v);number("radius",c.radius,v->c.radius=v);number("iconSize",c.iconSize,v->c.iconSize=v);}
 case 2->{number("maxIcons",c.maxIcons,v->c.maxIcons=v);number("fadeOutMillis",c.fadeOutMillis,v->c.fadeOutMillis=v);field("minOpacity",Double.toString(c.minOpacity),s->c.minOpacity=Double.parseDouble(s));field("maxOpacity",Double.toString(c.maxOpacity),s->c.maxOpacity=Double.parseDouble(s));}
 case 3,4,5->{var cats=List.of("master","music","records","weather","blocks","hostile","neutral","players","ambient","voice","ui");int start=(page-3)*5;for(int i=start;i<Math.min(start+5,cats.size());i++){String k=cats.get(i);toggle("category."+k,()->c.soundCategories.getOrDefault(k,true),v->c.soundCategories.put(k,v));}}
 case 7->{list("soundBlacklist",c.soundBlacklist,v->c.soundBlacklist=v);list("soundWhitelist",c.soundWhitelist,v->c.soundWhitelist=v);}
 case 6->{toggle("showSplashSounds",()->c.showSplashSounds,v->c.showSplashSounds=v);toggle("showSwimSounds",()->c.showSwimSounds,v->c.showSwimSounds=v);toggle("showSlimeSquishSounds",()->c.showSlimeSquishSounds,v->c.showSlimeSquishSounds=v);toggle("showStepSounds",()->c.showStepSounds,v->c.showStepSounds=v);addRenderableWidget(Button.builder(tr("catalog"),b->{flush();minecraft.gui.setScreen(new SoundCatalog(this,c));}).bounds(left(),top()+row++*stride(),panel(),20).build());}}
 int y=height-48;addRenderableWidget(Button.builder(Component.literal("<"),b->move(Math.max(0,page-1))).bounds(left(),y,panel()/4,20).build());addRenderableWidget(Button.builder(Component.literal((page+1)+" / 8"),b->{}).bounds(left()+panel()/4+2,y,panel()/2-4,20).build()).active=false;addRenderableWidget(Button.builder(Component.literal(">"),b->move(Math.min(7,page+1))).bounds(left()+panel()*3/4,y,panel()/4,20).build());
 addRenderableWidget(Button.builder(tr("save"),b->{flush();c.lastEnabled=Radar.enabled;Radar.config=c;c.save();onClose();}).bounds(left(),height-24,panel()/2-2,20).build());addRenderableWidget(Button.builder(tr("cancel"),b->onClose()).bounds(width/2+2,height-24,panel()/2-2,20).build());}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta){super.extractRenderState(g,mx,my,delta);g.text(font,"SoundRadar",width/2-font.width("SoundRadar")/2,12,0xffffffff,true);for(int i=0;i<labels.size();i++)if(!labels.get(i).isEmpty())g.text(font,tr(labels.get(i)),left(),top()+6+i*stride(),0xffffffff,true);}
 @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
