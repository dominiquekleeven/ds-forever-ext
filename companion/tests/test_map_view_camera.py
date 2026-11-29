"""JVM regression for Home's MapView, without Android drawing services.

Executes production selection/tap, marker derivation, camera lifecycle, sx/sy,
and numbered-marker render/registration bodies. Only UI/platform services are
doubles. No second camera model. Set KOTLIN_TEST_CACHE to the cached compiler/JRE.
Run: python3 companion/tests/test_map_view_camera.py [--baseline]
"""
from pathlib import Path
import os
import re
import subprocess
import sys
import tempfile


ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "companion/app/src/main/java/com/jrees/wowcompanion"
CACHE = Path(os.environ.get("KOTLIN_TEST_CACHE", "/tmp/opencode/questie-jvm-tests"))
source = (SRC / "MapView.kt").read_text()
if "--baseline" in sys.argv:
    source = subprocess.check_output(
        ["git", "show", "HEAD:companion/app/src/main/java/com/jrees/wowcompanion/MapView.kt"],
        cwd=ROOT, text=True,
    )


def body(signature):
    start = source.index(signature)
    opening = source.index("{", start)
    depth, end = 1, opening + 1
    while depth:
        depth += (source[end] == "{") - (source[end] == "}")
        end += 1
    return source[start:end]


def section(start, end):
    a = source.index(start)
    return source[a:source.index(end, a)]


HEADER = r'''
package com.jrees.wowcompanion
import org.json.JSONObject
import org.json.JSONArray
import kotlin.math.*
object Clock { var now = 10000L }
class RectF(var left:Float=0f,var top:Float=0f,var right:Float=1f,var bottom:Float=1f) {
 fun width()=right-left; fun height()=bottom-top
}
class MotionEvent(val x:Float,val y:Float)
class Canvas { fun drawCircle(x:Float,y:Float,r:Float,p:Paint){} }
class Paint { var color=0 }
object Color { fun argb(a:Int,r:Int,g:Int,b:Int)=0 }
object Ic { val FLIGHT=0;val VIGNETTE=0;val QUEST=0;val QUEST_DONE=0 }
object UiKit {
 enum class Quest { TURN_IN }
 fun questDisc(c:Canvas,x:Float,y:Float,size:Float,focus:Boolean=false,number:Int=0,state:Quest?=null){}
 fun questDiscMuted(c:Canvas,x:Float,y:Float,size:Float,marker:Boolean=false){}
 fun ghostDot(c:Canvas,x:Float,y:Float){}
}
object CursorRoute { fun goals(m:JSONObject?,e:JSONObject,id:Int)=emptyList<DoubleArray>() }
class ZoneRect {
 val valid=true;val width=2800.0;val height=1866.6667
 fun nx(y:Double)=y/width;fun ny(x:Double)=x/height
}
class Level
class Place { val levels=emptyList<Level>();val wxmin=0.0;val wxmax=1.0;val wymin=0.0;val wymax=1.0 }
class MapViewCamera {
 var map:JSONObject?=null;val rect:ZoneRect?=ZoneRect()
 var compact=false;var controls=false;var showTracker=true;var showHeader=false
 var width=960;var height=1080
 var zoom=3f;var zoomFloor=1f;val ZOOM_MAX=40f;var autoZoom=true;var autoZoomCur=3f
 var followPlayer=true;var recentreFrom:FloatArray?=null;var recentreStart=0L;val RECENTRE_MS=350f
 var focusRestoreZoom=Float.NaN;var zoomEase=Float.NaN;var lastZoomEaseAt=0L
 var panX=.5f;var panY=.5f;var camAncX=Float.NaN;var camAncY=0f
 var camResX=0f;var camResY=0f;var camLastPx=0f;var camLastPy=0f
 var autoCx=.5f;var autoCy=.5f;var lastCamAt=0L;val CAM_TAU=.22f
 var lastViewCx=.5f;var lastViewCy=.5f;var lastSide=0f
 var lastFieldW=0f;var lastFieldH=0f;var lastFieldTop=0f;var lastHalfX=0f;var lastHalfY=0f;var lastTrackPx=0f
 val TRACKER_W=360f;val BTN_GAP=12f;val LIST_COMPACT_W=.32f;var listKNow=0f
 val ARRIVE_PAD_YD=45f;val INDOOR_YD=65f;val CRUISE_YD=240f;val ARRIVE_YD=120f;val MAX_FRAME_YD=750f
 var corpse=false;var corpseX=.99;var corpseY=.99
 var morphOn=false;var morphOk=false;var morphOpening=false;var morphK=1f;var morphS0=1f;var morphP0x=0f;var morphP0y=0f
 val morphTo=RectF();val morphMap=FloatArray(6)
 var drawnS=0f;var drawnMx=0.0;var drawnMy=0.0;var drawnPx=0f;var drawnPy=0f;var drawnHints=false
 val cursor=MapCursor();var items:List<MapList.Item> = emptyList()
 val tracked=ArrayList<JSONObject>();val trackedNo=HashMap<Int,Int>();val questById=HashMap<Int,JSONObject>()
 val qdbSpots=ArrayList<QdbSpots.Spot>();val mkMid=ArrayList<Marker>();val mkTurnIn=ArrayList<Marker>()
 val qxy=DoubleArray(2);var trackedKnown=true;var trackedMap=1429
 var turnInPx=FloatArray(0);val dungeonNames=HashMap<Int,String>();var dentLogged=Int.MIN_VALUE;val OTHER_SPOTS=3
 var focusQid=0;var askedQid=0;var askedAt=0L;var onFocusQuest:((Int)->Unit)?={focusCalls++};var focusCalls=0
 val MIN_TOUCH_PX=112f
 var bubbleXY=FloatArray(64);var bubbleQ=IntArray(32);var bubbleN=0;val BUBBLE_HIT=40f;val BUBBLE_ART=64f
 val QUEST_ICON_PX=40f;val SVC_ICON_PX=32f;val QDB_SCALE=.8f;val ASK_MS=3000L
 val pRing=Paint();val pDaily=Paint();val pTrivial=Paint();val pArt=Paint()
 var untrackedDrawn=0;val discDrawn=HashSet<Int>();val discCount=HashMap<Int,Int>();var cityLean=false
 val travelHits=emptyList<Pair<TravelPoint,FloatArray>>()
 class TravelPoint(val text:String)
 class Marker(val x:Double,val y:Double,val shape:Int,val qid:Int=0,val guess:Boolean=false,val lead:Boolean=false)
 val SH_OBJECTIVE=1;val SH_TURNIN=2;val SH_AVAIL=3;val SH_AVAIL_DAILY=4;val SH_AVAIL_LOW=5
 val SH_OBJ_OTHER=6;val SH_DUNGEON=7;val SH_FLIGHT=8;val SH_VIGNETTE=9
 fun invalidate(){};fun postInvalidate(){};fun postInvalidateOnAnimation(){}
 fun stepFixedZoom(){};fun worldFrame(id:Int,w:Float,h:Float){};fun stepListK()=0f
 fun compactYd()=240;fun compactDown()=0f;fun compactMapping(r:RectF,o:FloatArray)=false
 fun hostX()=0f;fun hostY()=0f;fun hintsOn()=false
 fun placeHere(m:JSONObject):Place?=null;fun floorBlend(p:Place)=floatArrayOf(-1f,-1f,0f)
 fun levelWorldBox(p:Place,l:Level)=DoubleArray(4)
 fun corpseOnMap()=corpse
 fun psRelease(){};fun psMerged()=0;fun selQuest()=cursor.sel
 fun shownFocus()=focusQid;fun shownQuest(id:Int)=trackedNo.containsKey(id)
 fun listKeys()=MapList.stops(items);fun listShow(id:Int){}
 fun untrackedQuest(id:Int)=false;fun revealInList(id:Int){}
 fun focusOn(x:Double,y:Double,id:Int){error("unexpected fallback focus")}
 fun note(t:String){};fun absorbMe(m:JSONObject?){};fun deriveDbQuests(m:JSONObject){}
 fun on(l:QuestLayers.Layer)=true;fun discSeen(id:Int){}
 fun objDot(c:Canvas,x:Float,y:Float,a:Float){}
 fun drawDungeon(c:Canvas,x:Float,y:Float,n:String){}
 fun drawIcon(c:Canvas,i:Int,x:Float,y:Float,s:Float,p:Paint=Paint()){}
 fun drawQdbSpot(c:Canvas,x:Float,y:Float,s:QdbSpots.Spot){}
'''

methods = [
    "private fun computeFrame(", "private fun solveFrame(", "private fun selectedPoint(",
    "private fun revealSelected(", "private fun touchQuest(", "private fun askFocus(",
    "private fun questXY(", "private fun deriveMarkers(", "private fun deriveQdb(",
    "private fun addBubble(", "private fun touchItem(", "private fun landOn(",
    "private fun fullMapping(",
]
code = HEADER + "\n".join(body(m) for m in methods)
# Read tuning constants too: the test must use production smoothing, hit reach and tracker size.
for name in ("CAM_TAU", "RECENTRE_MS", "TRACKER_W", "BTN_GAP", "LIST_COMPACT_W", "ARRIVE_PAD_YD",
             "INDOOR_YD", "CRUISE_YD", "ARRIVE_YD", "MAX_FRAME_YD", "ZOOM_MAX", "BUBBLE_ART",
             "BUBBLE_HIT", "QUEST_ICON_PX", "SVC_ICON_PX", "QDB_SCALE", "ASK_MS"):
    value = re.search(rf"private val {name} = ([^\n]+)", source).group(1).split("//")[0].strip()
    code = re.sub(rf"\bval {name}=[^;\n]+", lambda _: f"val {name}={value}", code, count=1)
code += "\n" + (section("    private fun framesSelected(", "\n\n")
                 if "private fun framesSelected(" in source else "fun framesSelected(m:JSONObject)=false")
code += "\n" + section("    private fun trackerW(", "\n")
# Other list cases are outside this test. The tracked-row production dispatch remains intact.
code += r'''
 fun centreOnPlayer(){};fun openPlayerMenu(){};fun toggleTab(k:Int){}
 var onPlayerMenu:(()->Unit)?=null;var onPolestarChoose:(()->Unit)?=null
 fun psChoose()=false;fun psToggle(){}
 fun listFirst(){} // no UI list layout needed
 fun selectRow(){ touchItem(MapList.Item.Tracked(991)) }
 fun explicitFocus(){ askFocus(991) }
 fun tap(x:Float,y:Float):Boolean {
  val e=MotionEvent(x,y)
'''
code += body("override fun onSingleTapConfirmed(").split("{", 1)[1][:-1]
code += "\n}\n"
code += r'''
 fun load(x:Double,y:Double,questie:Boolean,ready:Boolean,playerX:Double=.5,playerY:Double=.5) {
  val e=JSONObject().put("id",991).put("ready",ready).put("watch",1)
  val p=JSONObject().put("m",1429).put("x",x).put("y",y)
  e.put("qdb",JSONObject().put(if(ready) "turnin" else "obj",JSONArray().put(p)))
  tracked.add(e);trackedNo[991]=1;questById[991]=e;items=listOf(MapList.Item.Tracked(991))
  map=JSONObject().put("mapID",1429).put("x",playerX).put("y",playerY)
  if(!questie) map!!.put("quests",JSONArray().put(JSONObject().put("questID",991).put("done",ready)
   .put("x",if(ready) .3 else x).put("y",if(ready) .3 else y).apply{if(ready){put("tx",x);put("ty",y)}}))
  deriveMarkers(map);deriveQdb(map)
 }
 fun manual(){ followPlayer=false;autoZoom=false;zoom=4f;autoZoomCur=4f;panX=.2f;panY=.3f;recentreFrom=null }
 fun settle(){repeat(240){Clock.now+=16;draw()}}
 fun bubble():Pair<Float,Float>?=(0 until bubbleN).firstOrNull{bubbleQ[it]==991}?.let{bubbleXY[it*2] to bubbleXY[it*2+1]}
 fun draw(){
  val m=map!!;val px=m.getDouble("x");val py=m.getDouble("y")
  val fw=width.toFloat();val fh=height.toFloat();val left=0f;val top=0f;val side=fw;val aspect=1.5f
  val c=Canvas()
'''
code += section("        if (!compact) {                     // the Map room's gestures", "\n        // ---- THE TERRAIN: the minimap tiles")
code += section("        val nT = mkTurnIn.size", "\n        // ---- POLESTAR'S GOAL")
code += "\n}\n}\n"

TESTS = r'''
package com.jrees.wowcompanion
import kotlin.math.*
fun main(){
 var count=0
 fun centered(v:MapViewCamera,label:String){
  val b=v.bubble() ?: error("$label: selected marker was not rendered/registered")
  val tx=v.lastTrackPx;val cx=(tx+v.width)/2f;val cy=v.height/2f
  check(abs(b.first-cx)<1f && abs(b.second-cy)<1f){"$label: actual bubble=$b expected=($cx,$cy), tracker=$tx zoom=${v.zoom}"}
  check(b.first>tx+32f && b.first<v.width-32f && b.second>32f && b.second<v.height-32f)
  count++
 }
 val points=listOf(.01 to .5,.99 to .5,.5 to .01,.5 to .99,.01 to .99,.99 to .01,.51 to .51)
 for((w,h) in listOf(960 to 1080,1240 to 1080,1920 to 1080,1080 to 1240))
 for(qdb in listOf(false,true)) for(ready in listOf(false,true)) for((x,y) in points)
 for(action in listOf("list","marker","explicit")){
  val v=MapViewCamera();v.width=w;v.height=h;v.load(x,y,qdb,ready)
  if(action=="marker"){
   // A marker tap starts from a manually panned map where that marker is visible.
   v.manual();v.zoom=1f;v.autoZoomCur=1f;v.panX=x.toFloat();v.panY=y.toFloat();v.draw()
   // Whole-zone may not show the edge on a short field. Pan at a non-zone zoom to reach it.
   v.zoom=2f;v.autoZoomCur=2f;v.draw()
   val hit=v.bubble()?:error("fixture marker not drawn")
   v.focusQid=991 // tapping an already focused bubble must still restore the selection camera
   check(v.tap(hit.first,hit.second));check(v.focusCalls==0)
  } else {
   v.draw();v.manual();v.selectRow()
   if(action=="explicit") {v.manual();v.focusQid=991;val calls=v.focusCalls;v.explicitFocus();check(v.focusCalls==calls)}
  }
  check(v.followPlayer && v.autoZoom)
  val oldX=v.lastViewCx;val oldY=v.lastViewCy
  Clock.now+=16;v.draw()
  if(abs(x-oldX)>.1 || abs(y-oldY)>.1) check(abs(v.lastViewCx-x)>1e-4 || abs(v.lastViewCy-y)>1e-4){"camera snapped"}
  v.settle();centered(v,"$w/$h qdb=$qdb ready=$ready point=$x/$y $action")
  // Moving the player keeps the selected destination centered; the easing still converges.
  v.map!!.put("x",.8).put("y",.2);v.settle();centered(v,"moving $action")
  // A manual look remains in charge until another selection.
  v.manual();v.draw();val pan=v.lastViewCx to v.lastViewCy;v.settle()
  check(!v.followPlayer && !v.autoZoom && pan==(v.lastViewCx to v.lastViewCy))
 }
 // Settled Home open projection and the render lifecycle agree, including tracker offset at zoom one.
 val v=MapViewCamera();v.load(.01,.99,false,false);v.draw();v.selectRow();v.settle()
 val out=FloatArray(6);check(v.mapping(out));check(abs(out[3]-.01f)<.001 && abs(out[4]-.99f)<.001)
 // Compact Home minimap remains player-centered, regardless of the selected quest.
 v.compact=true;v.settle();check(abs(v.drawnPx-v.width/2f)<.1f && abs(v.drawnPy-v.height/2f)<.1f)
 // No selected quest: the normal camera/whole-zone path still runs.
 v.compact=false;v.cursor.reset();v.autoZoom=false;v.zoom=1f;v.draw()
 check(v.lastViewCx==.5f && v.lastViewCy==.5f && v.lastTrackPx==0f)
 // Corpse has precedence, and indoors never use the selected-quest exception.
 v.selectRow();v.corpse=true;v.settle();check(!v.selectedMode());v.corpse=false
 v.map!!.put("indoors",true);v.settle();check(!v.selectedMode())
 println("$count final onDraw marker projection cases passed; manual, compact, whole-zone, corpse and indoor guards passed")
}
'''
# Public accessors only expose production fullMapping and selected-mode guards.
code = code.rsplit("}", 1)[0] + '''
 fun mapping(out:FloatArray)=fullMapping(map!!,map!!.getDouble("x"),map!!.getDouble("y"),RectF(0f,0f,width.toFloat(),height.toFloat()),out)
 fun selectedMode()=framesSelected(map!!)
}
'''

with tempfile.TemporaryDirectory(prefix="map-view-camera-", dir="/tmp/opencode") as temporary:
    work = Path(temporary)
    (work / "MapViewCamera.kt").write_text(code)
    (work / "Tests.kt").write_text(TESTS)
    (work / "SystemClock.kt").write_text(
        "package android.os\nobject SystemClock { fun elapsedRealtime()=com.jrees.wowcompanion.Clock.now }\n")
    (work / "Log.kt").write_text(
        "package android.util\nobject Log { fun i(tag:String,msg:String)=0 }\n")
    java = str(next(CACHE.glob("zulu*/bin/java")))
    cp = ":".join(str(CACHE / (name + ".jar")) for name in
                  ("compiler", "stdlib", "reflect", "script", "trove", "coroutines", "annotations", "json"))
    sources = list(work.glob("*.kt")) + [SRC / (name + ".kt") for name in
                                       ("MapCursor", "MapList", "MapQuestBook", "PolestarMerge", "QdbSpots", "FrameKeep", "QuestLayers")]
    subprocess.run([java, "-cp", cp, "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler", "-nowarn",
                    "-no-stdlib", "-no-reflect", "-jvm-target", "17", "-classpath", cp,
                    "-d", str(work / "tests.jar")] + list(map(str, sources)), check=True)
    subprocess.run([java, "-cp", str(work / "tests.jar") + ":" + cp,
                    "com.jrees.wowcompanion.TestsKt"], check=True)
