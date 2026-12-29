#!/bin/bash
# Arranca el ISO en un PC virtual con 2 GB y guarda capturas. Uso: probar.sh imagen.iso carpeta [minutos]
set -uo pipefail
ISO=$1; C=$2; MIN=${3:-8}; mkdir -p "$C"; C=$(realpath "$C"); M="$C/monitor"
cp /usr/share/OVMF/OVMF_VARS_4M.fd "$C/vars.fd"
K=(-cpu max); [ -w /dev/kvm ] && K=(-enable-kvm -cpu host)
qemu-system-x86_64 "${K[@]}" -smp 2 -m 2048 -display none -vga virtio -nic user,model=virtio -usb -device usb-tablet \
  -drive if=pflash,format=raw,readonly=on,file=/usr/share/OVMF/OVMF_CODE_4M.fd -drive if=pflash,format=raw,file="$C/vars.fd" \
  -cdrom "$ISO" -boot d -serial "file:$C/arranque.txt" -monitor "unix:$M,server,nowait" &
Q=$!
for i in $(seq 1 $((MIN * 2))); do
  sleep 30; kill -0 $Q 2>/dev/null || break
  echo "screendump $C/captura.ppm" | socat - "UNIX-CONNECT:$M" >/dev/null 2>&1; sleep 1
  [ -s "$C/captura.ppm" ] && convert "$C/captura.ppm" "$C/$(printf %02d "$i").png"
done
echo quit | socat - "UNIX-CONNECT:$M" >/dev/null 2>&1; wait $Q 2>/dev/null
rm -f "$C/vars.fd" "$C/captura.ppm" "$M"; ls "$C"
