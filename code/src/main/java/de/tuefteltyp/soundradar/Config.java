package de.tuefteltyp.soundradar;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;
public final class Config {
 public int startupDefaultsRevision=0;
 public boolean enabledByDefault=false, rememberToggleState=false, lastEnabled=false, distanceBasedOpacity=true, distanceBasedSize=false, showDistance=false, mergeSimilarSounds=true, ignoreOwnSounds=true, showWhileGuiOpen=false;
 public boolean showSplashSounds=true, showSwimSounds=true, showSlimeSquishSounds=true, showStepSounds=true;
 public int radius=16, iconSize=16, maxIcons=32, fadeOutMillis=300;
 public double minOpacity=.15, maxOpacity=1;
 public Set<String> disabledSounds=new HashSet<>();
 public Map<String,Boolean> soundCategories=new LinkedHashMap<>();
 public List<String> soundWhitelist=new ArrayList<>(), soundBlacklist=new ArrayList<>();
 private static final Path PATH=FabricLoader.getInstance().getConfigDir().resolve("soundradar.json");
 private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 public Config(){for(String s:List.of("master","music","records","weather","blocks","hostile","neutral","players","ambient","voice","ui")) soundCategories.put(s,!List.of("music","records","voice","ui").contains(s));}
 public void normalize(){radius=Math.clamp(radius,1,256);iconSize=Math.clamp(iconSize,8,40);maxIcons=Math.clamp(maxIcons,1,128);fadeOutMillis=Math.clamp(fadeOutMillis,0,3000);minOpacity=Double.isFinite(minOpacity)?Math.clamp(minOpacity,0,1):.15;maxOpacity=Double.isFinite(maxOpacity)?Math.clamp(maxOpacity,minOpacity,1):1;if(soundCategories==null)soundCategories=new LinkedHashMap<>();new Config().soundCategories.forEach(soundCategories::putIfAbsent);soundCategories.entrySet().removeIf(e->e.getKey()==null||e.getValue()==null);if(disabledSounds==null)disabledSounds=new HashSet<>();disabledSounds.removeIf(x->x==null||x.isBlank());soundWhitelist=cleanPatterns(soundWhitelist);soundBlacklist=cleanPatterns(soundBlacklist);}
 private static List<String> cleanPatterns(List<String> list){return list==null?new ArrayList<>():new ArrayList<>(list.stream().filter(Objects::nonNull).map(String::trim).filter(s->!s.isEmpty()).distinct().toList());}
 public static Config load(){Config c=new Config();try{if(Files.exists(PATH)){Config read=GSON.fromJson(Files.readString(PATH),Config.class);if(read!=null)c=read;}c.normalize();if(c.startupDefaultsRevision<1){c.enabledByDefault=false;c.rememberToggleState=false;c.lastEnabled=false;c.startupDefaultsRevision=1;c.save();}else if(!Files.exists(PATH))c.save();}catch(Exception e){LoggerFactory.getLogger("SoundRadar").warn("Cannot read config",e);}c.normalize();return c;}
 public void save(){normalize();try{Files.createDirectories(PATH.getParent());Path tmp=PATH.resolveSibling(PATH.getFileName()+".tmp");Files.writeString(tmp,GSON.toJson(this));try{Files.move(tmp,PATH,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,PATH,StandardCopyOption.REPLACE_EXISTING);}}catch(Exception e){LoggerFactory.getLogger("SoundRadar").error("Cannot save config",e);}}
 public boolean allowsSound(String id,String category){
  if(disabledSounds.contains(id)||!soundCategories.getOrDefault(category,true))return false;
  if(matches(soundBlacklist,id)||(!soundWhitelist.isEmpty()&&!matches(soundWhitelist,id)))return false;
  String path=id.substring(id.indexOf(':')+1).toLowerCase(Locale.ROOT);
  if(!showSplashSounds&&(path.contains("splash")||path.contains("splashing")))return false;
  if(!showSwimSounds&&path.contains("swim"))return false;
  if(!showSlimeSquishSounds&&(path.startsWith("entity.slime.")||path.startsWith("entity.magma_cube."))&&(path.contains("squish")||path.contains("jump")))return false;
  return showStepSounds||!(path.endsWith(".step")||path.contains(".step.")||path.endsWith(".footstep"));
 }
 private static boolean matches(List<String> patterns,String id){
  for(String raw:patterns){if(raw==null)continue;String pattern=raw.trim();if(pattern.isEmpty())continue;
   StringBuilder regex=new StringBuilder();for(String part:pattern.split("\\*",-1)){if(regex.length()>0)regex.append(".*");regex.append(java.util.regex.Pattern.quote(part));}
   if(id.matches(regex.toString()))return true;
  }return false;
 }
 public Config copy(){return GSON.fromJson(GSON.toJson(this),Config.class);}
}
