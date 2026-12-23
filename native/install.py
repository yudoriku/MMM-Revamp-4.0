import shutil
main = "android/app/src/main"
shutil.copytree("native/res", main + "/res", dirs_exist_ok=True)
shutil.copytree("native/java", main + "/java/com/mmm/moneymanager", dirs_exist_ok=True)
p = main + "/AndroidManifest.xml"
s = open(p).read()
open(p, "w").write(s.replace("</application>", open("native/receivers.xml").read() + "</application>"))
