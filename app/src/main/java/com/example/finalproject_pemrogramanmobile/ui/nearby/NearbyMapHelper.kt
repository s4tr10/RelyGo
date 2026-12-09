package com.example.finalproject_pemrogramanmobile.ui.nearby

import com.example.finalproject_pemrogramanmobile.data.model.NearbyPlace
import com.example.finalproject_pemrogramanmobile.data.model.RoutePoint
import com.example.finalproject_pemrogramanmobile.data.model.RouteStep
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import java.util.Locale
import kotlin.math.cos
import kotlin.math.hypot

/**
 * Pure-Kotlin helper that builds the embedded interactive map HTML, auto-fit zoom/center,
 * escaped marker/route JSON, live route progress math, and JS bridge for in-app navigation.
 */
object NearbyMapHelper {

    private data class RouteProjection(
        val distanceMeters: Double,
        val segmentIndex: Int,
        val projLat: Double,
        val projLon: Double
    )

    private fun closestProjectionOnPolyline(
        userLat: Double,
        userLon: Double,
        points: List<RoutePoint>
    ): RouteProjection? {
        if (points.isEmpty()) return null
        if (points.size == 1) {
            val pt = points[0]
            return RouteProjection(
                distanceMeters = SensorMath.haversineDistanceMeters(userLat, userLon, pt.lat, pt.lon),
                segmentIndex = 0,
                projLat = pt.lat,
                projLon = pt.lon
            )
        }
        val cosLat = cos(Math.toRadians(userLat)).coerceAtLeast(0.01)
        val mPerDegLat = 111320.0
        val mPerDegLon = 111320.0 * cosLat
        var best: RouteProjection? = null

        for (i in 0 until points.lastIndex) {
            val a = points[i]
            val b = points[i + 1]
            val ax = (a.lon - userLon) * mPerDegLon
            val ay = (a.lat - userLat) * mPerDegLat
            val bx = (b.lon - userLon) * mPerDegLon
            val by = (b.lat - userLat) * mPerDegLat
            val dx = bx - ax
            val dy = by - ay
            val lenSq = dx * dx + dy * dy
            val t = if (lenSq > 1e-6) ((-ax * dx - ay * dy) / lenSq).coerceIn(0.0, 1.0) else 0.0
            val px = ax + t * dx
            val py = ay + t * dy
            val dist = hypot(px, py)
            if (best == null || dist < best.distanceMeters) {
                best = RouteProjection(
                    distanceMeters = dist,
                    segmentIndex = i,
                    projLat = a.lat + t * (b.lat - a.lat),
                    projLon = a.lon + t * (b.lon - a.lon)
                )
            }
        }
        return best
    }

    fun distanceToRouteMeters(
        userLat: Double,
        userLon: Double,
        points: List<RoutePoint>
    ): Double {
        return closestProjectionOnPolyline(userLat, userLon, points)?.distanceMeters ?: Double.MAX_VALUE
    }

    fun computeRemainingRouteMeters(
        userLat: Double,
        userLon: Double,
        points: List<RoutePoint>
    ): Double {
        if (points.isEmpty()) return 0.0
        if (points.size == 1) {
            return SensorMath.haversineDistanceMeters(userLat, userLon, points[0].lat, points[0].lon)
        }
        val proj = closestProjectionOnPolyline(userLat, userLon, points) ?: return 0.0
        val segEnd = points[proj.segmentIndex + 1]
        var remaining = SensorMath.haversineDistanceMeters(proj.projLat, proj.projLon, segEnd.lat, segEnd.lon)
        for (i in (proj.segmentIndex + 1) until points.lastIndex) {
            val p1 = points[i]
            val p2 = points[i + 1]
            remaining += SensorMath.haversineDistanceMeters(p1.lat, p1.lon, p2.lat, p2.lon)
        }
        return remaining
    }

    fun findBestStepIndex(
        userLat: Double,
        userLon: Double,
        steps: List<RouteStep>,
        currentIndex: Int,
        snapThresholdMeters: Double = 45.0
    ): Int {
        if (steps.isEmpty()) return 0
        val clamped = currentIndex.coerceIn(0, steps.lastIndex)
        var bestIdx = clamped
        for (j in (clamped + 1)..steps.lastIndex) {
            val step = steps[j]
            val dist = SensorMath.haversineDistanceMeters(userLat, userLon, step.lat, step.lon)
            if (dist <= snapThresholdMeters) {
                bestIdx = j
            }
        }
        return bestIdx
    }

    fun computeInitialZoom(nearestDistanceMeters: Double?): Int {
        if (nearestDistanceMeters == null) return 14
        return when {
            nearestDistanceMeters <= 450.0 -> 15
            nearestDistanceMeters <= 1000.0 -> 14
            nearestDistanceMeters <= 2000.0 -> 13
            nearestDistanceMeters <= 4000.0 -> 12
            nearestDistanceMeters <= 8500.0 -> 11
            nearestDistanceMeters <= 17000.0 -> 10
            else -> 9
        }
    }

    fun computeInitialCenter(
        userLat: Double,
        userLon: Double,
        nearest: NearbyPlace?
    ): Pair<Double, Double> {
        if (nearest == null || nearest.distanceMeters <= 400.0) {
            return userLat to userLon
        }
        return ((userLat + nearest.lat) / 2.0) to ((userLon + nearest.lon) / 2.0)
    }

    fun buildMarkersJson(places: List<NearbyPlace>): String {
        val items = places.take(15).joinToString(",") { place ->
            val safeName = escapeJson(place.name)
            String.format(
                Locale.US,
                "{\"lat\":%.6f,\"lon\":%.6f,\"name\":\"%s\"}",
                place.lat,
                place.lon,
                safeName
            )
        }
        return "[$items]"
    }

    fun buildRoutePointsJson(points: List<RoutePoint>): String {
        val items = points.joinToString(",") { pt ->
            String.format(Locale.US, "[%.6f,%.6f]", pt.lat, pt.lon)
        }
        return "[$items]"
    }

    fun escapeJsString(value: String): String {
        return escapeJson(value).replace("'", "\\'")
    }

    private fun escapeJson(value: String): String {
        val sb = StringBuilder(value.length + 8)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '<' -> sb.append("\\u003C")
                '>' -> sb.append("\\u003E")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    fun buildMapHtml(
        userLat: Double,
        userLon: Double,
        places: List<NearbyPlace>,
        darkMode: Boolean = false
    ): String {
        val nearest = places.firstOrNull()
        val initialZoom = computeInitialZoom(nearest?.distanceMeters)
        val (centerLat, centerLon) = computeInitialCenter(userLat, userLon, nearest)
        val markersJson = buildMarkersJson(places)
        val canvasBg = if (darkMode) "#151C32" else "#FFF9EA"
        val bodyClass = if (darkMode) " class=\"dark\"" else ""
        val isDarkJs = if (darkMode) "true" else "false"

        return """
            <!doctype html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
            <style>
            html,body{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:$canvasBg;font-family:-apple-system,BlinkMacSystemFont,sans-serif}
            #map{position:relative;width:100%;height:100%;touch-action:none;user-select:none;overflow:hidden}
            #tiles,#pins{position:absolute;inset:0;overflow:hidden}
            body.dark #tiles{filter:invert(93%) hue-rotate(180deg) brightness(0.92) contrast(0.94) saturate(0.85)}
            #routeSvg{position:absolute;inset:0;width:100%;height:100%;pointer-events:none;overflow:visible}
            .tile{position:absolute;left:0;top:0;width:256px;height:256px;pointer-events:none;opacity:0;transition:opacity .16s ease-out;will-change:transform}
            .tile.ready{opacity:1}
            .me-wrap{position:absolute;width:32px;height:32px;margin:-16px 0 0 -16px;pointer-events:none}
            .me-halo{position:absolute;inset:0;border-radius:50%;background:rgba(39,64,140,0.22);animation:mePulse 2.2s ease-out infinite}
            .me-dot{position:absolute;left:7px;top:7px;width:12px;height:12px;border-radius:50%;background:#27408C;border:3px solid #FFFFFF;box-shadow:0 2px 6px rgba(0,0,0,0.28)}
            .pin{position:absolute;width:14px;height:14px;margin:-9px 0 0 -9px;border-radius:50%;background:#B34E34;border:2px solid #FFFFFF;box-shadow:0 2px 6px rgba(0,0,0,0.25);cursor:pointer;transition:opacity .22s ease}
            .pin.dim{opacity:0.35}
            .pin-dest{position:absolute;width:24px;height:24px;margin:-12px 0 0 -12px;border-radius:50%;background:rgba(179,78,52,0.22);display:flex;align-items:center;justify-content:center;cursor:pointer}
            .pin-dest-core{width:14px;height:14px;border-radius:50%;background:#B34E34;border:3px solid #FFFFFF;box-shadow:0 2px 8px rgba(0,0,0,0.34)}
            #tip{position:absolute;left:12px;bottom:12px;background:#FFFFFF;color:#151C32;border:1px solid #E6D9C4;border-radius:12px;padding:6px 11px;font-size:12px;font-weight:600;display:none;max-width:72%;box-shadow:0 4px 14px rgba(0,0,0,0.12)}
            .attrib{position:absolute;right:8px;bottom:6px;background:rgba(255,255,255,0.88);color:#151C32;border-radius:6px;padding:2px 6px;font-size:10px;pointer-events:none;transition:opacity .2s ease}
            .zoom{position:absolute;right:10px;top:10px;display:flex;flex-direction:column;gap:6px;transition:opacity .2s ease}
            .zbtn{width:34px;height:34px;border-radius:10px;border:1px solid #E6D9C4;background:#FFFFFF;color:#151C32;font-size:18px;font-weight:bold;line-height:30px;padding:0;box-shadow:0 2px 6px rgba(0,0,0,0.08)}
            body.dark #tip,body.dark .zbtn{background:#202A45;color:#F5F1E7;border-color:#354363}
            body.dark .attrib{background:rgba(32,42,69,0.90);color:#F5F1E7}
            body.dark .me-halo{background:rgba(255,229,138,0.24)}
            body.dark .me-dot{background:#FFE58A;border-color:#151C32}
            body.dark .pin,body.dark .pin-dest-core{background:#E69A83}
            body.dark .pin-dest{background:rgba(230,154,131,0.25)}
            .route-flow{animation:routeFlow 1.5s linear infinite}
            @keyframes mePulse{0%{transform:scale(0.65);opacity:0.85}75%{transform:scale(1.35);opacity:0}100%{transform:scale(1.35);opacity:0}}
            @keyframes routeFlow{from{stroke-dashoffset:28}to{stroke-dashoffset:0}}
            @media (prefers-reduced-motion: reduce){
              .me-halo,.route-flow{animation:none}
              .tile{transition:none}
            }
            </style>
            </head>
            <body$bodyClass>
            <div id="map">
              <div id="tiles"></div>
              <svg id="routeSvg" xmlns="http://www.w3.org/2000/svg"></svg>
              <div id="pins"></div>
              <div id="tip"></div>
              <div id="attrib" class="attrib">Esri, OSRM, OSM</div>
              <div id="zoomBox" class="zoom">
                <button class="zbtn" onclick="zoomBy(1)">+</button>
                <button class="zbtn" onclick="zoomBy(-1)">-</button>
              </div>
            </div>
            <script>
            var isDark=$isDarkJs,uLat=$userLat,uLon=$userLon,cLat=$centerLat,cLon=$centerLon,z=$initialZoom;
            var initCLat=cLat,initCLon=cLon,initZ=z;
            var pins=$markersJson;
            var routePts=[],destPin=null,routeFallback=false,navMode=false,padTop=0,padBottom=0;
            var activeTiles={},animId=0,rafPending=false;
            var map=document.getElementById('map'),tilesEl=document.getElementById('tiles'),routeSvg=document.getElementById('routeSvg'),pinsEl=document.getElementById('pins'),tip=document.getElementById('tip'),zoomBox=document.getElementById('zoomBox'),attrib=document.getElementById('attrib');
            function lon2x(lo,zm){return (lo+180)/360*256*Math.pow(2,zm);}
            function lat2y(la,zm){var r=la*Math.PI/180;return (1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*256*Math.pow(2,zm);}
            function x2lon(x,zm){return x/(256*Math.pow(2,zm))*360-180;}
            function y2lat(y,zm){var n=Math.PI-2*Math.PI*y/(256*Math.pow(2,zm));return 180/Math.PI*Math.atan(0.5*(Math.exp(n)-Math.exp(-n)));}
            function tileUrl(step,zm,tx,ty){
              if(step===0)return 'https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/'+zm+'/'+ty+'/'+tx;
              if(step===1)return 'https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/'+zm+'/'+ty+'/'+tx;
              return 'https://tile.openstreetmap.org/'+zm+'/'+tx+'/'+ty+'.png';
            }
            function onTileErr(el){
              var s=parseInt(el.getAttribute('data-s'),10)+1;
              if(s>2){el.onerror=null;el.style.display='none';return;}
              var zm=el.getAttribute('data-z'),tx=el.getAttribute('data-x'),ty=el.getAttribute('data-y');
              el.setAttribute('data-s',String(s));
              el.src=tileUrl(s,zm,tx,ty);
            }
            function scheduleRender(){
              if(rafPending)return;
              rafPending=true;
              requestAnimationFrame(function(){rafPending=false;render();});
            }
            function escHtml(s){
              return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
            }
            function renderTiles(left,top,w,h){
              var x0=Math.floor(left/256)-1,x1=Math.floor((left+w)/256)+1;
              var y0=Math.floor(top/256)-1,y1=Math.floor((top+h)/256)+1;
              var n=Math.pow(2,z),keep={};
              for(var tx=x0;tx<=x1;tx++){
                for(var ty=y0;ty<=y1;ty++){
                  if(ty<0||ty>=n)continue;
                  var wx=((tx%n)+n)%n;
                  var key=z+'_'+tx+'_'+ty;
                  keep[key]=true;
                  var px=Math.round(tx*256-left),py=Math.round(ty*256-top);
                  var img=activeTiles[key];
                  if(!img){
                    img=document.createElement('img');
                    img.className='tile';
                    img.setAttribute('data-s','0');
                    img.setAttribute('data-z',String(z));
                    img.setAttribute('data-x',String(wx));
                    img.setAttribute('data-y',String(ty));
                    img.onload=function(){this.classList.add('ready');};
                    img.onerror=function(){onTileErr(this);};
                    img.src=tileUrl(0,z,wx,ty);
                    tilesEl.appendChild(img);
                    activeTiles[key]=img;
                  }
                  img.style.transform='translate3d('+px+'px,'+py+'px,0)';
                }
              }
              for(var k in activeTiles){
                if(!keep[k]){
                  if(activeTiles[k].parentNode===tilesEl)tilesEl.removeChild(activeTiles[k]);
                  delete activeTiles[k];
                }
              }
            }
            function renderRoute(left,top,w,h){
              if(!routePts||routePts.length<2){
                routeSvg.innerHTML='';
                return;
              }
              routeSvg.setAttribute('viewBox','0 0 '+w+' '+h);
              var pts=[];
              for(var i=0;i<routePts.length;i++){
                var px=(lon2x(routePts[i][1],z)-left).toFixed(1);
                var py=(lat2y(routePts[i][0],z)-top).toFixed(1);
                pts.push(px+','+py);
              }
              var dStr=pts.join(' ');
              if(routeFallback){
                var fCase=isDark?'#202A45':'#FFFFFF';
                var fLine=isDark?'#E69A83':'#B34E34';
                routeSvg.innerHTML='<polyline points="'+dStr+'" fill="none" stroke="'+fCase+'" stroke-width="9" stroke-linecap="round" stroke-linejoin="round" stroke-opacity="0.92"/><polyline points="'+dStr+'" fill="none" stroke="'+fLine+'" stroke-width="5" stroke-linecap="round" stroke-linejoin="round" stroke-dasharray="10 8"/>';
              }else{
                var rCase=isDark?'#151C32':'#FFFFFF';
                var rLine=isDark?'#8199D5':'#27408C';
                var rFlow=isDark?'#FFE58A':'#AFC8E8';
                routeSvg.innerHTML='<polyline points="'+dStr+'" fill="none" stroke="'+rCase+'" stroke-width="10" stroke-linecap="round" stroke-linejoin="round" stroke-opacity="0.95"/><polyline points="'+dStr+'" fill="none" stroke="'+rLine+'" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/><polyline class="route-flow" points="'+dStr+'" fill="none" stroke="'+rFlow+'" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" stroke-dasharray="10 18"/>';
              }
            }
            function render(){
              var w=map.clientWidth||320,h=map.clientHeight||196;
              var visMidY=navMode?(padTop+Math.max(40,h-padTop-padBottom)/2):(h/2);
              var cx=lon2x(cLon,z),cy=lat2y(cLat,z),left=cx-w/2,top=cy-visMidY;
              renderTiles(left,top,w,h);
              renderRoute(left,top,w,h);
              var meX=Math.round(lon2x(uLon,z)-left),meY=Math.round(lat2y(uLat,z)-top);
              var pHtml='<div class="me-wrap" style="left:'+meX+'px;top:'+meY+'px"><div class="me-halo"></div><div class="me-dot"></div></div>';
              for(var i=0;i<pins.length;i++){
                var p=pins[i],px=Math.round(lon2x(p.lon,z)-left),py=Math.round(lat2y(p.lat,z)-top);
                var cls=(routePts&&routePts.length>=2)?'pin dim':'pin';
                pHtml+='<div class="'+cls+'" data-i="'+i+'" style="left:'+px+'px;top:'+py+'px"></div>';
              }
              if(destPin){
                var dx=Math.round(lon2x(destPin.lon,z)-left),dy=Math.round(lat2y(destPin.lat,z)-top);
                pHtml+='<div class="pin-dest" title="'+escHtml(destPin.name)+'" style="left:'+dx+'px;top:'+dy+'px"><div class="pin-dest-core"></div></div>';
              }
              pinsEl.innerHTML=pHtml;
              var els=pinsEl.querySelectorAll('.pin');
              for(var k=0;k<els.length;k++){
                els[k].onclick=function(ev){
                  ev.stopPropagation();
                  var item=pins[parseInt(this.getAttribute('data-i'),10)];
                  tip.textContent=item.name;
                  tip.style.display='block';
                };
              }
            }
            function animateTo(tLat,tLon,tZ,durMs){
              if(animId)cancelAnimationFrame(animId);
              var reduce=window.matchMedia&&window.matchMedia('(prefers-reduced-motion: reduce)').matches;
              if(reduce||durMs<=0){
                cLat=tLat;cLon=tLon;
                if(typeof tZ==='number')z=Math.max(8,Math.min(18,Math.round(tZ)));
                render();
                return;
              }
              var sLat=cLat,sLon=cLon,start=performance.now();
              if(typeof tZ==='number')z=Math.max(8,Math.min(18,Math.round(tZ)));
              function step(now){
                var p=Math.min(1,(now-start)/durMs);
                var e=1-Math.pow(1-p,3);
                cLat=sLat+(tLat-sLat)*e;
                cLon=sLon+(tLon-sLon)*e;
                render();
                if(p<1){animId=requestAnimationFrame(step);}else{animId=0;}
              }
              animId=requestAnimationFrame(step);
            }
            function fitBounds(coords){
              var minLa=90,maxLa=-90,minLo=180,maxLo=-180;
              for(var i=0;i<coords.length;i++){
                var la=coords[i][0],lo=coords[i][1];
                if(la<minLa)minLa=la;if(la>maxLa)maxLa=la;
                if(lo<minLo)minLo=lo;if(lo>maxLo)maxLo=lo;
              }
              var w=Math.max(220,(map.clientWidth||320)-64);
              var h=Math.max(160,(map.clientHeight||480)-padTop-padBottom-64);
              var bestZ=14;
              for(var tz=16;tz>=9;tz--){
                var spanX=Math.abs(lon2x(maxLo,tz)-lon2x(minLo,tz));
                var spanY=Math.abs(lat2y(minLa,tz)-lat2y(maxLa,tz));
                if(spanX<=w&&spanY<=h){bestZ=tz;break;}
                bestZ=tz;
              }
              animateTo((minLa+maxLa)/2,(minLo+maxLo)/2,bestZ,420);
            }
            window.setRoute=function(pointsArr,dLat,dLon,dName,isFallback){
              routePts=Array.isArray(pointsArr)?pointsArr:[];
              destPin={lat:dLat,lon:dLon,name:dName||''};
              routeFallback=Boolean(isFallback);
              tip.style.display='none';
              if(routePts.length>=2){
                var all=routePts.concat([[uLat,uLon],[dLat,dLon]]);
                fitBounds(all);
              }else{
                render();
              }
            };
            window.updateUserPosition=function(lat,lon,follow){
              uLat=lat;uLon=lon;
              if(follow&&!drag){animateTo(lat,lon,null,260);}else{scheduleRender();}
            };
            window.focusPin=function(lat,lon,name){
              animateTo(lat,lon,Math.max(z,15),320);
              if(name){tip.textContent=name;tip.style.display='block';}
            };
            window.recenterOnUser=function(){
              tip.style.display='none';
              animateTo(uLat,uLon,Math.max(z,16),360);
            };
            window.setNavMode=function(active,topPx,bottomPx){
              navMode=Boolean(active);
              padTop=topPx||0;
              padBottom=bottomPx||0;
              zoomBox.style.opacity=navMode?'0':'1';
              zoomBox.style.pointerEvents=navMode?'none':'auto';
              attrib.style.opacity=navMode?'0':'1';
              scheduleRender();
            };
            window.clearRoute=function(){
              routePts=[];destPin=null;routeFallback=false;
              animateTo(initCLat,initCLon,initZ,360);
            };
            function zoomBy(d){z=Math.max(8,Math.min(18,z+d));render();}
            window.zoomBy=zoomBy;
            var drag=false,sx=0,sy=0,scx=0,scy=0,pannedNotified=false;
            var ptrs={},pinchStartDist=0;
            function pointerIds(){return Object.keys(ptrs);}
            function pairDist(){
              var ids=pointerIds();
              if(ids.length<2)return 0;
              var a=ptrs[ids[0]],b=ptrs[ids[1]];
              return Math.hypot(a.x-b.x,a.y-b.y);
            }
            map.addEventListener('pointerdown',function(e){
              if(e.target.className==='zbtn'||e.target.classList.contains('pin'))return;
              ptrs[e.pointerId]={x:e.clientX,y:e.clientY};
              if(animId){cancelAnimationFrame(animId);animId=0;}
              var count=pointerIds().length;
              if(count===1){
                drag=true;pannedNotified=false;sx=e.clientX;sy=e.clientY;scx=lon2x(cLon,z);scy=lat2y(cLat,z);tip.style.display='none';
              }else if(count===2){
                drag=false;
                pinchStartDist=pairDist();
              }
            });
            window.addEventListener('pointermove',function(e){
              if(ptrs[e.pointerId]){ptrs[e.pointerId]={x:e.clientX,y:e.clientY};}
              var count=pointerIds().length;
              if(count>=2){
                drag=false;
                var d=pairDist();
                if(pinchStartDist>10&&d>10){
                  var ratio=d/pinchStartDist;
                  if(ratio>=1.28){zoomBy(1);pinchStartDist=d;}
                  else if(ratio<=0.78){zoomBy(-1);pinchStartDist=d;}
                }
                return;
              }
              if(!drag)return;
              var moveX=e.clientX-sx,moveY=e.clientY-sy;
              if(!pannedNotified&&Math.hypot(moveX,moveY)>6){
                pannedNotified=true;
                if(window.RelyMapBridge&&window.RelyMapBridge.onUserPan){window.RelyMapBridge.onUserPan();}
              }
              cLon=x2lon(scx-moveX,z);
              cLat=y2lat(scy-moveY,z);
              scheduleRender();
            });
            function clearPointer(e){
              delete ptrs[e.pointerId];
              var count=pointerIds().length;
              if(count<2)pinchStartDist=0;
              if(count===0)drag=false;
            }
            window.addEventListener('pointerup',clearPointer);
            window.addEventListener('pointercancel',clearPointer);
            window.addEventListener('resize',scheduleRender);
            if(window.ResizeObserver){
              new ResizeObserver(function(){scheduleRender();}).observe(map);
            }
            render();
            </script>
            </body>
            </html>
        """.trimIndent()
    }
}
