package pe.com.mympromefar.app_inventario.parsers;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import pe.com.mympromefar.app_inventario.DTO.Mensaje;

public class ParseMensaje {

    public static Mensaje fromJSON(String jsonString) throws Exception {
        Mensaje dto = new Mensaje();
        try {
            JSONObject json = new JSONObject(jsonString);
            // Manejo de nuevo formato del servidor (exito/mensaje)
            if (json.has("exito")) {
                dto.setBmensaje(json.getBoolean("exito"));
                dto.cmensaje = json.has("mensaje") ? json.getString("mensaje") : "";
            } else {
                // Backward compatibility con formato antiguo (bmensaje/cmensaje)
                dto.setBmensaje(json.getBoolean("bmensaje"));
                dto.cmensaje = json.has("cmensaje") ? json.getString("cmensaje") : "";
            }
            dto.nsaldo = json.has("nsaldo") ? json.getString("nsaldo") : "";

        } catch (Exception e) {
            System.out.println("EXCEPTION: "+e);
            throw new Exception("Error al convertir mensaje con el Usuario");
        }
        return dto;
    }

    public static Mensaje fromJSON(JSONObject json) throws Exception {
        Mensaje dto = new Mensaje();
        try {
            // Manejo de nuevo formato del servidor (exito/mensaje)
            if (json.has("exito")) {
                dto.setBmensaje(json.getBoolean("exito"));
                dto.cmensaje = json.has("mensaje") ? json.getString("mensaje") : "";
            } else {
                // Backward compatibility con formato antiguo (bmensaje/cmensaje)
                dto.setBmensaje(json.getBoolean("bmensaje"));
                dto.cmensaje = json.has("cmensaje") ? json.getString("cmensaje") : "";
            }
            dto.nsaldo = json.has("nsaldo") ? json.getString("nsaldo") : "";
        } catch (Exception e) {
            throw new Exception("Error al iniciar sesion con el Usuario");
        }
        return dto;
    }

    public static ArrayList<Mensaje> listFromJSON(String jsonString) throws Exception {
        ArrayList<Mensaje> lista = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(jsonString);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Mensaje d = fromJSON(o);
                lista.add(d);
            }
        } catch (Exception e) {
            throw new Exception("Error al mostrar las Usuarios");
        }
        return lista;
    }
}
