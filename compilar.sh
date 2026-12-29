#!/bin/bash
# Compila, prueba y firma Vidrio. Necesita: android-sdk-platform-23 aapt dalvik-exchange zipalign apksigner y un JDK.
set -euo pipefail
cd "$(dirname "$0")"
J=/usr/lib/android-sdk/platforms/android-23/android.jar
CLAVE=${VIDRIO_CLAVE:-$HOME/.vidrio/clave.jks}
rm -rf obra; mkdir -p obra/pruebas obra/clases salida
javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -d obra/pruebas src/os/vidrio/{Trazo,Textos,Funciones,Reparto,Glifos}.java pruebas/os/vidrio/Pruebas.java
java -cp obra/pruebas os.vidrio.Pruebas
javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -bootclasspath "$J" -d obra/clases src/os/vidrio/*.java
dalvik-exchange --dex --min-sdk-version=26 --output=obra/classes.dex obra/clases
aapt package -f -M AndroidManifest.xml -S res -I "$J" -0 arsc -F obra/base.apk
(cd obra && zip -q base.apk classes.dex)
zipalign -f 4 obra/base.apk obra/alineado.apk
if [ ! -f "$CLAVE" ]; then
  mkdir -p "$(dirname "$CLAVE")"
  keytool -genkeypair -keystore "$CLAVE" -storepass vidrio -keypass vidrio -alias vidrio -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Vidrio"
fi
apksigner sign --ks "$CLAVE" --ks-pass pass:vidrio --out salida/Vidrio.apk obra/alineado.apk
apksigner verify --verbose salida/Vidrio.apk | grep -E "Verif"
aapt dump badging salida/Vidrio.apk | grep -E "^package|sdkVersion|targetSdk"
ls -l salida/Vidrio.apk
