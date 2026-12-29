#!/bin/bash
# Rehace un ISO de Android para PC (Bliss OS Go) como Black Wolf OS.
# Uso: sudo iso/crear-iso.sh entrada.iso salida.iso
set -euo pipefail
[ $# -eq 2 ] && [ "$(id -u)" = 0 ] || { echo "Uso: sudo $0 entrada.iso salida.iso"; exit 2; }
ENTRADA=$(realpath "$1"); SALIDA=$(realpath -m "$2"); AQUI=$(cd "$(dirname "$0")" && pwd)
OBRA=$(mktemp -d "$(dirname "$SALIDA")/obra.XXXX"); mkdir "$OBRA"/{iso,original,nuevo,revision,dentro}
limpiar() { for m in dentro nuevo revision original; do umount "$OBRA/$m" 2>/dev/null || true; done; rm -rf "$OBRA"; }
trap limpiar EXIT
falla() { echo "ERROR: $*" >&2; exit 1; }

abrir() { # imagen carpeta
  mount -o loop,ro "$1" "$2" 2>/dev/null && return
  case $1 in *.efs) erofsfuse "$1" "$2" >/dev/null 2>&1 && mountpoint -q "$2" && return ;; esac
  falla "no puedo abrir $(basename "$1")"
}

echo "1/6 Abriendo la imagen"
xorriso -osirrox on -indev "$ENTRADA" -extract / "$OBRA/iso" >/dev/null 2>&1 || falla "no puedo leer el ISO"
IMAGEN=$(cd "$OBRA/iso" && ls system.efs system.sfs 2>/dev/null | head -1 || true)
[ -n "$IMAGEN" ] || falla "no encuentro system.efs ni system.sfs"
abrir "$OBRA/iso/$IMAGEN" "$OBRA/original"
ANIDADA=; [ ! -f "$OBRA/original/system.img" ] || ANIDADA=1

echo "2/6 Copiando el sistema"
if [ $ANIDADA ]; then
  # Bliss guarda el sistema en un system.img (ext4): se cambia una copia, que conserva permisos y etiquetas.
  mkdir "$OBRA/caja"; cp -a --sparse=always "$OBRA/original/." "$OBRA/caja/"
  mount -o loop,rw "$OBRA/caja/system.img" "$OBRA/nuevo" || falla "no puedo abrir system.img para escribir"
else
  cp -a "$OBRA/original/." "$OBRA/nuevo/"
  chown --reference="$OBRA/original" "$OBRA/nuevo"; chmod --reference="$OBRA/original" "$OBRA/nuevo"
fi
R="$OBRA/nuevo"; S="$R"; [ -d "$R/system/priv-app" ] && S="$R/system"
[ -d "$S/priv-app" ] && [ -f "$S/build.prop" ] || falla "no parece un sistema Android"
etiqueta() { getfattr --only-values -n security.selinux "$S/priv-app" 2>/dev/null | tr -d '\0' || true; }
E=$(etiqueta); echo "   etiqueta de seguridad: ${E:-ninguna}"
poner() { # origen destino
  install -D -o 0 -g 0 -m 644 "$1" "$2"; chmod 755 "$(dirname "$2")"
  [ -z "$E" ] || setfattr -n security.selinux -v "$E" "$2" "$(dirname "$2")"
}

echo "3/6 Poniendo Vidrio y quitando lo que sobra"
poner "$AQUI/Vidrio.apk" "$S/priv-app/Vidrio/Vidrio.apk"
for k in "$AQUI"/extra/*.apk; do
  [ -f "$k" ] || continue
  n=$(basename "$k" .apk)
  if find "$R" -xdev -type d -iname "$n*" | grep -q .; then echo "   ya venía: $n"; continue; fi
  poner "$k" "$S/app/$n/$n.apk"; echo "   añadida: $n"
  t=$(mktemp -d); unzip -q "$k" 'lib/x86_64/*' -d "$t" 2>/dev/null || true
  for l in "$t"/lib/x86_64/*.so; do
    [ -f "$l" ] || continue
    poner "$l" "$S/app/$n/lib/x86_64/$(basename "$l")"; chmod 755 "$S/app/$n/lib"
    [ -z "$E" ] || setfattr -n security.selinux -v "$E" "$S/app/$n/lib"
  done
  rm -rf "$t"
done
for a in Email Exchange2 EasterEgg PhotoTable BasicDreams LiveWallpapersPicker Stk Traceur PrintSpooler PrintRecommendationService BuiltInPrintService WallpaperBackup; do
  for d in "$S" "$R/system_ext" "$S/system_ext" "$R/product" "$S/product"; do
    for t in app priv-app; do
      if [ -d "$d/$t/$a" ] && [ ! -L "$d" ]; then rm -rf "${d:?}/$t/$a"; echo "   quitada: $a"; fi
    done
  done
done
# Provision (el asistente inicial) empata con Vidrio y Android preguntaría cuál abrir. Lo único que hace es
# marcar el equipo como configurado: se quita y lo marca init.sh al terminar cada arranque.
I="$S/etc/init.sh"; P=$(find "$R" -xdev -type d -path '*/priv-app/Provision' | head -1)
if [ -n "$P" ]; then
  grep -q '^function do_bootcomplete()' "$I" || falla "init.sh ha cambiado: no puedo quitar Provision"
  awk '{print} /^function do_bootcomplete\(\)/{f=1} f&&/^{/{print "\tsettings put global device_provisioned 1\n\tsettings put secure user_setup_complete 1"; f=0}' "$I" > "$OBRA/init.sh"
  grep -q device_provisioned "$OBRA/init.sh" && bash -n "$OBRA/init.sh" || falla "no pude cambiar init.sh"
  cat "$OBRA/init.sh" > "$I"; rm -rf "$P"; echo "   quitada: Provision"
fi
hay=0
while IFS= read -r b; do cat "$AQUI/bootanimation.zip" > "$b"; hay=1; done < <(find "$R" -xdev -type f -name 'bootanimation*.zip')
[ $hay = 1 ] || poner "$AQUI/bootanimation.zip" "$S/media/bootanimation.zip"
sed -i 's/^ro\.build\.display\.id=.*/ro.build.display.id=Black Wolf OS 0.1/' "$S/build.prop"
printf '\n# Black Wolf OS\nro.blackwolf.version=0.1\nro.config.low_ram=true\n' >> "$S/build.prop"
[ -z "$E" ] || setfattr -n security.selinux -v "$E" "$S/build.prop" # sed -i crea un archivo nuevo, sin etiqueta

"$AQUI/surface3.sh" "$R" | tee "$SALIDA.surface3.txt"

echo "4/6 Comprimiendo el sistema"
FUENTE="$OBRA/nuevo"
if [ $ANIDADA ]; then
  fstrim "$OBRA/nuevo" 2>/dev/null || true # lo borrado no debe ocupar sitio en el ISO
  umount "$OBRA/nuevo"; FUENTE="$OBRA/caja"
  e2fsck -fn "$OBRA/caja/system.img" >/dev/null 2>&1 || falla "system.img quedó dañado"
fi
case $IMAGEN in
  *.efs) mkfs.erofs -zlz4hc -C65536 "$OBRA/$IMAGEN" "$FUENTE" >/dev/null ;;
  *.sfs) mksquashfs "$FUENTE" "$OBRA/$IMAGEN" -comp gzip -noappend -quiet -no-progress ;;
esac
rm -rf "$FUENTE"

echo "5/6 Creando el ISO"
CAMBIOS=(-map "$OBRA/$IMAGEN" "/$IMAGEN"); mkdir "$OBRA/menus"; n=0
while IFS= read -r c; do
  n=$((n+1)); sed -E "/menuentry|menu title|menu label|submenu|^[[:space:]]*set title/I s/Bliss[- ]?OS/Black Wolf OS/g" "$OBRA/iso/$c" > "$OBRA/menus/$n"
  cmp -s "$OBRA/iso/$c" "$OBRA/menus/$n" || CAMBIOS+=(-map "$OBRA/menus/$n" "/$c")
done < <(cd "$OBRA/iso" && find . -type f -name '*.cfg' | sed 's|^\./||')
rm -f "$SALIDA"
if ! xorriso -indev "$ENTRADA" -outdev "$SALIDA" -boot_image any replay "${CAMBIOS[@]}" -commit > "$OBRA/registro" 2>&1; then
  # El arranque original no se puede calcar: se rehace para UEFI, que es lo que usa la Surface.
  echo "   rehaciendo el arranque UEFI"
  rm -f "$SALIDA"
  EFI=$(cd "$OBRA/iso" && find . -iname 'efi*.img' | sed 's|^\./||' | head -1)
  [ -n "$EFI" ] || falla "no encuentro el arranque UEFI"
  VOL=$(xorriso -indev "$ENTRADA" -pvd_info 2>/dev/null | sed -n "s/^Volume Id *: *//p" | tr -d "'")
  mv "$OBRA/$IMAGEN" "$OBRA/iso/$IMAGEN"
  for k in $(seq 5 3 $((${#CAMBIOS[@]} - 1))); do cp "${CAMBIOS[$((k-1))]}" "$OBRA/iso${CAMBIOS[$k]}"; done
  xorriso -as mkisofs -iso-level 3 -R -J -joliet-long -V "${VOL:-BLACKWOLFOS}" -e "$EFI" -no-emul-boot -isohybrid-gpt-basdat \
    -o "$SALIDA" "$OBRA/iso" > "$OBRA/registro" 2>&1 || { tail -5 "$OBRA/registro"; falla "no se pudo crear el ISO"; }
fi
[ -s "$SALIDA" ] || falla "no se creó el ISO"

echo "6/6 Revisando"
umount "$OBRA/original"; rm -rf "$OBRA/iso"; mkdir "$OBRA/iso"
xorriso -osirrox on -indev "$SALIDA" -extract "/$IMAGEN" "$OBRA/iso/$IMAGEN" >/dev/null 2>&1
abrir "$OBRA/iso/$IMAGEN" "$OBRA/revision"
D="$OBRA/revision"
if [ $ANIDADA ]; then D="$OBRA/dentro"; mount -o loop,ro "$OBRA/revision/system.img" "$D" || falla "no puedo abrir el system.img nuevo"; fi
V=$(find "$D" -name Vidrio.apk | head -1)
cmp "$V" "$AQUI/Vidrio.apk" || falla "Vidrio no quedó bien dentro"
[ -z "$E" ] || [ "$(getfattr --only-values -n security.selinux "$V" | tr -d '\0')" = "$E" ] || falla "etiquetas de seguridad"
xorriso -indev "$SALIDA" -report_el_torito plain 2>/dev/null | grep -q UEFI || falla "el ISO no arranca en UEFI"
(cd "$(dirname "$SALIDA")" && sha256sum "$(basename "$SALIDA")" > "$(basename "$SALIDA").sha256")
ls -lh "$SALIDA"
