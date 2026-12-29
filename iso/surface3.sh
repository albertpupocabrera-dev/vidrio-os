#!/bin/bash
# Comprueba si un sistema trae los controladores de la Surface 3 (no Pro). Uso: surface3.sh carpeta-del-sistema
set -uo pipefail
R=$1; L=$(mktemp); trap 'rm -f "$L"' EXIT
find "$R" -xdev -name '*.ko*' -printf '%f\n' | sed -E 's/\.ko.*//' > "$L"
find "$R" -xdev -name modules.builtin -exec cat {} + | sed -E 's|.*/||; s/\.ko$//' >> "$L"
sed -i 's/-/_/g' "$L"
mal=0
ver() { # nombre controlador...
  local n=$1 falta=""; shift
  for m in "$@"; do grep -qxF "$m" "$L" || falta="$falta $m"; done
  if [ -z "$falta" ]; then echo "SI     $n"; else echo "FALTA  $n:$falta"; mal=1; fi
}
echo "Controladores de la Surface 3"
ver "Pantalla y gráficos" i915
ver "Táctil y lápiz" surface3_spi spi_pxa2xx_platform
ver "Wifi" mwifiex_pcie
ver "Bluetooth" btusb
ver "Batería" surface3_power
ver "Botones" surface3_button
ver "Sonido" snd_soc_sst_cht_bsw_rt5645
ver "Teclado Type Cover" hid_multitouch
if find "$R" -xdev -path '*mrvl/pcie8897*' | grep -q .; then echo "SI     Firmware del wifi"; else echo "FALTA  Firmware del wifi"; mal=1; fi
if find "$R" -xdev -name 'fw_sst_22a8*' | grep -q .; then echo "SI     Firmware del sonido"; else echo "FALTA  Firmware del sonido"; mal=1; fi
[ $mal = 0 ] && echo "Está todo. Aun así, pruébalo desde el USB." || echo "Falta algo: revísalo antes de borrar Windows."
exit 0
