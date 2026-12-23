import subprocess,sys
v=sys.argv[1]; D="android/app/src/commonMain/kotlin/fr/gemsofrod/encyclopedie/scene/"
def sub(f,a,b):
    s=open(D+f).read(); assert s.count(a)==1,a; open(D+f,"w").write(s.replace(a,b))
FIN="        pen.finish()\n"
V="vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, dark(tint, 0.58f), dark(tint, 0.46f), dark(tint, 0.64f), dark(tint, 0.84f))"
G="glow(180f, 84f, 190f, light(tint, 0.05f), 0.70f)"
if v in("cristaux-sansfinition","cristaux-aucun"): sub("ScenePen.kt",FIN,"")
if v in("cristaux-anciensudio","cristaux-aucun"):
    sub("SceneGems.kt",V,"vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, dark(tint, 0.35f), dark(tint, 0.72f))"); sub("SceneGems.kt",G,"glow(180f, 100f, 170f, tint, 0.55f)")
if v=="cristaux-troiscouleurs":
    sub("SceneGems.kt",V,"vertical(rect(0f, 0f, SCENE_W, SCENE_H), 0f, SCENE_H, dark(tint, 0.52f), dark(tint, 0.56f), dark(tint, 0.84f))")
    sub("ScenePen.kt","intArrayOf(0, 0, 0, fade(dark, 0.16f), fade(dark, 0.52f))","intArrayOf(0, fade(dark, 0.05f), fade(dark, 0.52f))")
if v=="cristaux-v1011":
    subprocess.check_call("git fetch --depth 1 origin main && git rm -rq --cached "+D+" && rm -rf "+D+" && git checkout FETCH_HEAD -- "+D+" android/app/src/main/java/fr/gemsofrod/encyclopedie/ui/components/ArticleAnimation.kt",shell=True)
print(subprocess.run(["git","diff","--stat","HEAD"],capture_output=True,text=True).stdout)
