package os.vidrio;

import java.util.LinkedHashMap;
import java.util.Map;

/** Iconos propios de Vidrio: dos colores de fondo, una capa translúcida y un trazo principal (lienzo de 24). */
final class Glifos {
    final String clave, capa, trazo;
    final int claro, oscuro;

    private Glifos(String clave, int claro, int oscuro, String capa, String trazo) {
        this.clave = clave; this.claro = claro; this.oscuro = oscuro; this.capa = capa; this.trazo = trazo;
    }

    static final Map<String, Glifos> TODOS = new LinkedHashMap<String, Glifos>();

    private static void g(String c, int a, int b, String capa, String t) { TODOS.put(c, new Glifos(c, a, b, capa, t)); }

    static {
        g("archivos", 0xFFFFB648, 0xFFEC7A10, "M5 4h5l2 2.5h7A1.5 1.5 0 0 1 20.5 8v6h-17V5.5A1.5 1.5 0 0 1 5 4Z", "M5 10h14a2 2 0 0 1 2 2v5.5a2.5 2.5 0 0 1-2.5 2.5h-13A2.5 2.5 0 0 1 3 17.5V12a2 2 0 0 1 2-2Z");
        g("navegador", 0xFF5AA2FF, 0xFF2159DC, "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18Z", "M17 7l-3.2 6.8L7 17l3.2-6.800Z");
        g("notas", 0xFFFFD257, 0xFFDE9A00, "M6.5 3h11A1.5 1.5 0 0 1 19 4.5v15a1.5 1.5 0 0 1-1.500 1.500h-11A1.500 1.500 0 0 1 5 19.500v-15A1.500 1.500 0 0 1 6.500 3Z", "M8 7h8v2H8ZM8 11h8v2H8ZM8 15h5v2H8Z");
        g("fotos", 0xFFB07BFF, 0xFF6B2FD0, "M16.500 4a3 3 0 1 0 0 6 3 3 0 0 0 0-6Z", "M3 19.500l6.500-10 4.200 6.300 2.300-3.300 5 7Z");
        g("calendario", 0xFFFF7A72, 0xFFD42F3E, "M4 10.500h16V19a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2Z", "M6 4h12a2 2 0 0 1 2 2v3H4V6a2 2 0 0 1 2-2ZM7 13.500h4v4H7Z");
        g("musica", 0xFFFF76AC, 0xFFD32367, "M3 12h.01", "M9 5.500L19 3.500V16a3 3 0 1 1-2-2.830V8L11 9.200V18a3 3 0 1 1-2-2.830Z");
        g("camara", 0xFF7C8296, 0xFF3A3F52, "M5 7h2.500L9 4.500h6L16.500 7H19a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2Z", "M12 9a4.200 4.200 0 1 0 0 8.400 4.200 4.200 0 0 0 0-8.400Z");
        g("correo", 0xFF4FC4F7, 0xFF0C7FC4, "M3 9.500l9 7 9-7V17a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z", "M3 7a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2l-9 7Z");
        g("mapas", 0xFF4FD08A, 0xFF12834A, "M5 20a7 2 0 1 0 14 0 7 2 0 1 0-14 0Z", "M12 2.500A6.500 6.500 0 0 0 5.500 9C5.500 13.800 12 19.500 12 19.500S18.500 13.800 18.500 9A6.500 6.500 0 0 0 12 2.500ZM12 6.500a2.500 2.500 0 1 1 0 5 2.500 2.500 0 0 1 0-5Z");
        g("reloj", 0xFF5B5FA8, 0xFF262A63, "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18Z", "M11 6.500h2V11l3.500 2.200-1.100 1.700L11 12.200Z");
        g("tienda", 0xFF3CCFC0, 0xFF0B7F78, "M8 8V7a4 4 0 0 1 8 0v1h-2V7a2 2 0 0 0-4 0v1Z", "M5 8.500h14l-1 10.700a2 2 0 0 1-2 1.800H8a2 2 0 0 1-2-1.800Z");
        g("ajustes", 0xFFA3AABD, 0xFF646B80, "M3 7h18v3H3ZM3 14.500h18v3H3Z", "M8 5.200a3.300 3.300 0 1 0 0 6.600 3.300 3.300 0 0 0 0-6.600ZM16 12.700a3.300 3.300 0 1 0 0 6.600 3.300 3.300 0 0 0 0-6.600Z");
        g("calculadora", 0xFFFF9A62, 0xFFD9501A, "M6 3h12a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z", "M7 6h10v4H7ZM7 12.500h4v2H7ZM13 12.500h4v2h-4ZM7 16.500h4v2H7ZM13 16.500h4v2h-4Z");
        g("contactos", 0xFF7D8BFF, 0xFF3D45CF, "M4 20.500a8 7 0 0 1 16 0Z", "M12 3.500a4 4 0 1 0 0 8 4 4 0 0 0 0-8Z");
        g("grabadora", 0xFFFF6B7E, 0xFFB81D3C, "M5 11h2a5 5 0 0 0 10 0h2a7 7 0 0 1-6 6.900V21h-2v-3.100A7 7 0 0 1 5 11Z", "M12 3a3.500 3.500 0 0 1 3.500 3.500v5a3.500 3.500 0 0 1-7 0v-5A3.500 3.500 0 0 1 12 3Z");
        g("descargas", 0xFF45C7D8, 0xFF0D7288, "M4 17h16v3H4Z", "M10.500 4h3v6H17l-5 5.500L7 10h3.500Z");
        g("tiempo", 0xFF6FB6FF, 0xFF2B6FD2, "M16 4a4 4 0 1 0 0 8 4 4 0 0 0 0-8Z", "M7 19a4 4 0 0 1-0.500-8A5.500 5.500 0 0 1 17 12.200 3.500 3.500 0 0 1 17 19Z");
        g("video", 0xFFC06BF2, 0xFF7A21B4, "M5 5h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2Z", "M10 8.500l6 3.500-6 3.500Z");
        g("libros", 0xFFC79A6B, 0xFF8A5526, "M21 5.500c-3-1-6-0.500-8.500 1V20c2.500-1.500 5.500-2 8.500-1Z", "M3 5.500c3-1 6-0.500 8.500 1V20c-2.500-1.500-5.500-2-8.500-1Z");
        g("juegos", 0xFF8FD14F, 0xFF4B8A14, "M7.500 7h9a5.500 5.500 0 0 1 0 11c-2 0-2.500-2-4.500-2s-2.500 2-4.500 2a5.500 5.500 0 0 1 0-11Z", "M7 10h1.600v1.700h1.700v1.600H8.600V15H7v-1.700H5.300v-1.600H7ZM16 11a1.500 1.500 0 1 0 0 3 1.500 1.500 0 0 0 0-3Z");
        g("mensajes", 0xFF6FD0E8, 0xFF1E7FA8, "M9 8h10a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2v2.5l-3.500-2.500H9a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2Z", "M5 3h11a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H8.500L5 17v-3a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z");
    }
}
