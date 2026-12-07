package bot;

// ============================================================
//  LogicaBot.java  ->  EL ARCHIVO DEL ALUMNO
//  Aqui va la logica de TU bot. La diferencia con otros bots:
//  este bot NO trae los datos adentro. Cada respuesta se la
//  pregunta a TU API usando ClienteApi, y el JSON que vuelve
//  se acomoda como texto para Telegram.
//
//  Ya trae UN comando resuelto como ejemplo: listar.
//  Ese ejemplo espera que tu API responda un arreglo de
//  objetos con los campos id y nombre, asi:
//
//      [ {"id": 1, "nombre": "Ejemplo"}, ... ]
//
//  Si tu API usa otros nombres de campo u otras rutas,
//  ajustas las lineas marcadas y listo.
//
//  Tu trabajo en este archivo:
//    1. Cambiar la ruta del ejemplo por la ruta de TU recurso.
//    2. Completar el comando buscar (patron marcado abajo).
//    3. Completar el comando agregar (patron marcado abajo).
//    4. Escribir el menu con TUS comandos.
// ============================================================

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("/start")) {
                return menu();
            }
            if (minusculas.equals("categorias")) {
                return listarCategorias();
            }
            if (minusculas.startsWith("agregarcat ")) {
                return agregarCategoria(texto);
            }
            if (minusculas.equals("listar")) {
                return listar();
            }
            if (minusculas.startsWith("buscar ")) {
                return buscar(texto);
            }
            if (minusculas.startsWith("agregar ")) {
                return agregar(texto);
            }
            return "No entendi. Escribe menu para ver lo que puedo hacer.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que este en linea e intentalo de nuevo.";
        }
    }

    // Escribe aqui TUS comandos, como los va a escribir el usuario.
    private String menu() {
        return "Hola, soy tu bot de la Tienda. Comandos:\n"
                + "- categorias : ver todas las categorias\n"
                + "- agregarcat Nombre : crear una categoria nueva\n"
                + "- listar : ver todos los productos con descuento\n"
                + "- buscar 1 : ver el detalle de un producto por ID\n"
                + "- agregar Nombre, 1500, 1 : crear producto (nombre, precio, idCategoria)";
    }

    // --------------------------------------------------------
    //  EJEMPLO RESUELTO: listar
    //  Patron: pedir el JSON con ClienteApi, recorrer el
    //  arreglo y armar el texto linea por linea.
    // --------------------------------------------------------
    private String listarCategorias() throws Exception {
        String json = api.get("/api/categorias");
        if (json == null) {
            return "No se encontro la ruta de categorias.";
        }
        JSONArray categorias = new JSONArray(json);
        if (categorias.isEmpty()) {
            return "No hay categorias registradas aun. Usa: agregarcat Electronica";
        }

        StringBuilder sb = new StringBuilder("Categorias:\n");
        for (int i = 0; i < categorias.length(); i++) {
            JSONObject c = categorias.getJSONObject(i);
            sb.append(c.getLong("id")).append(". ")
                    .append(c.getString("nombre")).append("\n");
        }
        return sb.toString();
    }

    private String agregarCategoria(String texto) throws Exception {
        String nombre = texto.substring("agregarcat".length()).trim();
        if (nombre.isEmpty()) {
            return "Escribe el nombre. Ejemplo: agregarcat Electronica";
        }

        JSONObject body = new JSONObject();
        body.put("nombre", nombre);

        int status = api.post("/api/categorias", body.toString());
        if (status == 201) {
            return "Categoria creada correctamente: " + nombre;
        }
        if (status == 401) {
            return "Error 401: revisa usuario y contrasena en credenciales.txt.";
        }
        return "Error " + status + ": no se pudo crear la categoria.";
    }

    private String listar() throws Exception {
        String json = api.get("/api/productos");
        if (json == null) {
            return "La API no encontro la ruta /api/productos.";
        }
        JSONArray elementos = new JSONArray(json);
        if (elementos.isEmpty()) {
            return "Aun no hay productos registrados. Crea una categoria y luego usa agregar.";
        }

        StringBuilder sb = new StringBuilder("Productos:\n");
        for (int i = 0; i < elementos.length(); i++) {
            JSONObject e = elementos.getJSONObject(i);
            sb.append(e.getLong("id")).append(". ")
                    .append(e.getString("nombre"));

            if (e.has("categoria") && !e.isNull("categoria")) {
                sb.append(" [").append(e.getString("categoria")).append("]");
            }
            if (e.has("precio")) {
                double precio = e.getDouble("precio");
                sb.append(" $").append(precio);

                if (e.has("precioFinal")) {
                    double precioFinal = e.getDouble("precioFinal");
                    if (precioFinal != precio) {
                        int desc = e.optInt("porcentajeDescuento", 0);
                        sb.append(" -> $").append(precioFinal)
                                .append(" (-").append(desc).append("%)");
                    }
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    // --------------------------------------------------------
    //  TU TURNO: buscar
    //  El usuario escribe: buscar 1
    //  Pasos:
    //    1. Separa el texto con split(" ") y toma el id.
    //    2. Pide api.get("/api/recurso/" + id)  (la ruta de ejemplo; ajusta a la tuya).
    //    3. Si ClienteApi devuelve null, la API respondio 404:
    //       contesta que no se encontro.
    //    4. Si hay JSON, leelo con new JSONObject(json) y
    //       arma el texto con los datos, como en listar.
    // --------------------------------------------------------
    private String buscar(String texto) throws Exception {
        String[] partes = texto.split("\\s+");
        if (partes.length < 2) {
            return "Indica el ID. Ejemplo: buscar 1";
        }

        String id = partes[1].trim();
        String json = api.get("/api/productos/" + id);
        if (json == null) {
            return "No se encontro ningun producto con ID " + id + ".";
        }

        JSONObject e = new JSONObject(json);
        double precio = e.getDouble("precio");
        double precioFinal = e.optDouble("precioFinal", precio);
        int desc = e.optInt("porcentajeDescuento", 0);
        String cat = e.optString("categoria", "Sin categoria");

        return "Detalle del producto:\n"
                + "ID: " + e.getLong("id") + "\n"
                + "Nombre: " + e.getString("nombre") + "\n"
                + "Categoria: " + cat + "\n"
                + "Precio base: $" + precio + "\n"
                + "Descuento aplicado: " + desc + "%\n"
                + "Precio final: $" + precioFinal;
    }

    // --------------------------------------------------------
    //  TU TURNO: agregar
    //  Define UN formato simple y escribelo en tu menu,
    //  por ejemplo:  agregar Nombre, 250, 1
    //  Pasos:
    //    1. Quita la palabra agregar y separa los datos
    //       con split(",").
    //    2. Arma el JSON con new JSONObject() y put(...)
    //       por cada campo.
    //    3. Manda api.post("/api/recurso", json.toString())
    //       (tu ruta). ClienteApi ya pone el Basic Auth solo,
    //       leyendo tu archivo credenciales.txt.
    //    4. Segun el codigo que devuelva, contesta:
    //       201 -> se creo; 401 -> credenciales malas;
    //       400 -> datos malos o incompletos.
    // --------------------------------------------------------
    private String agregar(String texto) throws Exception {
        String datos = texto.substring("agregar".length()).trim();
        String[] partes = datos.split(",");
        if (partes.length != 3) {
            return "Formato incorrecto. Usa: agregar Nombre, Precio, IdCategoria\nEjemplo: agregar Laptop Gamer, 15000, 1";
        }

        try {
            String nombre = partes[0].trim();
            double precio = Double.parseDouble(partes[1].trim());
            long categoriaId = Long.parseLong(partes[2].trim());

            JSONObject body = new JSONObject();
            body.put("nombre", nombre);
            body.put("precio", precio);
            body.put("categoriaId", categoriaId);

            int status = api.post("/api/productos", body.toString());
            if (status == 201) {
                return "Producto registrado correctamente: " + nombre;
            }
            if (status == 401) {
                return "Error 401: credenciales incorrectas en credenciales.txt.";
            }
            if (status == 400) {
                return "Error 400: datos invalidos o el ID de categoria no existe.";
            }
            return "Error inesperado de la API (codigo " + status + ").";
        } catch (NumberFormatException ex) {
            return "El precio y el ID de categoria deben ser numeros. Ejemplo: agregar Laptop, 12000, 1";
        }
    }
}
