package de.tuefteltyp.soundradar;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
public final class Radar implements ClientModInitializer {
 static Config config=new Config(); static boolean enabled;
 private static final Map<SoundInstance,Mark> marks=new IdentityHashMap<>();
 private static Object world;
 record Mark(String id,String category,double x,double y,double z,long seen,boolean active){}
 record Draw(Mark mark,double distance,double x,double y,double opacity){}
 public void onInitializeClient(){config=Config.load();enabled=config.rememberToggleState?config.lastEnabled:config.enabledByDefault;
 var key=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.soundradar.toggle",InputConstants.Type.KEYBOARD,InputConstants.KEY_R,KeyMapping.Category.register(Identifier.fromNamespaceAndPath("soundradar","main"))));
 ClientTickEvents.END_CLIENT_TICK.register(mc->{if(world!=mc.level){clear();world=mc.level;}while(key.consumeClick()){if(mc.player==null||mc.gui.screen()!=null)continue;enabled=!enabled;if(!enabled)clear();if(config.rememberToggleState){config.lastEnabled=enabled;config.save();}if(mc.player!=null)mc.gui.hud.setOverlayMessage(Component.translatable(enabled?"soundradar.on":"soundradar.off"),false);}});
 HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("soundradar","radar"),(g,t)->render(g));}
 public static void clear(){marks.clear();}
 public static void capture(Map<SoundInstance,ChannelAccess.ChannelHandle> channels){if(!enabled||Minecraft.getInstance().level==null){clear();return;}long now=System.nanoTime()/1000000L; marks.replaceAll((s,m)->new Mark(m.id,m.category,m.x,m.y,m.z,m.seen,false));
 for(var e:channels.entrySet()){var s=e.getKey();if(s.isRelative()||e.getValue()==null||e.getValue().isStopped())continue;marks.put(s,new Mark(s.getIdentifier().toString(),s.getSource().name().toLowerCase(Locale.ROOT),s.getX(),s.getY(),s.getZ(),now,true));}
 marks.values().removeIf(m->!m.active&&now-m.seen>config.fadeOutMillis);}
 static void render(GuiGraphicsExtractor g){var mc=Minecraft.getInstance();if(!enabled||mc.player==null||mc.level==null||(!config.showWhileGuiOpen&&mc.gui.screen()!=null))return;
 var camera=mc.gameRenderer.mainCamera();var pos=camera.position();var f=camera.forwardVector();var u=camera.upVector();double rx=f.y()*u.z()-f.z()*u.y(),ry=f.z()*u.x()-f.x()*u.z(),rz=f.x()*u.y()-f.y()*u.x();
 long now=System.nanoTime()/1000000L;List<Draw> draws=new ArrayList<>();for(Mark m:marks.values()){
 if(!config.allowsSound(m.id,m.category))continue;
 double x=m.x-pos.x,y=m.y-pos.y,z=m.z-pos.z,d=Math.sqrt(x*x+y*y+z*z);if(!Double.isFinite(d)||d>config.radius)continue;
 if(config.ignoreOwnSounds&&m.category.equals("players")&&d<1.8)continue;
 double right=x*rx+y*ry+z*rz,up=x*u.x()+y*u.y()+z*u.z(),forward=x*f.x()+y*f.y()+z*f.z();double az=Math.atan2(right,forward),el=Math.atan2(up,Math.hypot(right,forward));
 double px=Math.sin(az)*Math.cos(el),py=(1-Math.cos(az))*.5*Math.cos(el)-Math.sin(el);py=Math.clamp(py,-1,1);
 double a=config.distanceBasedOpacity?config.maxOpacity-(config.maxOpacity-config.minOpacity)*d/config.radius:config.maxOpacity;if(!m.active){if(config.fadeOutMillis==0)continue;a*=Math.max(0,1-(now-m.seen)/(double)config.fadeOutMillis);}if(a<=0)continue;draws.add(new Draw(m,d,px,py,a));}
 draws.sort(Comparator.comparingDouble(Draw::distance));int w=g.guiWidth(),h=g.guiHeight();if(w<24||h<48)return;List<int[]> placed=new ArrayList<>();Set<String> merged=new HashSet<>();int count=0;
 for(Draw a:draws){if(count>=config.maxIcons)break;int size=config.distanceBasedSize?Math.max(8,(int)(config.iconSize*(1-.5*a.distance/config.radius))):config.iconSize;int x=(int)(w*.5+a.x*Math.max(0,w*.5-size-6)),y=(int)(h*.5+a.y*Math.max(0,h*.5-size-24));String k=a.mark.id+":"+Math.round(a.mark.x/2)+":"+Math.round(a.mark.y/2)+":"+Math.round(a.mark.z/2);if(config.mergeSimilarSounds&&!merged.add(k))continue;
 int ox=x,oy=y;boolean free=false;for(int i=0;i<25;i++){int dx=i==0?0:((i-1)%5-2)*(size+2),dy=i==0?0:((i-1)/5-2)*(size+2);x=Math.clamp(ox+dx,size,Math.max(size,w-size));y=Math.clamp(oy+dy,size,Math.max(size,h-size-22));free=true;for(int[] q:placed)if(Math.abs(q[0]-x)<(q[2]+size)/2+2&&Math.abs(q[1]-y)<(q[2]+size)/2+2){free=false;break;}if(free)break;}if(!free)continue;placed.add(new int[]{x,y,size});count++;
 Icons.draw(g,a.mark.id,a.mark.category,x,y,size,a.opacity);int color=((int)(a.opacity*255)<<24)|0xffffff;if(config.showDistance){String text=Math.round(a.distance)+"m";int tx=Math.clamp(x+size/2+2,0,Math.max(0,w-mc.font.width(text)));g.text(mc.font,text,tx,y-4,color,true);}
 }}
}
