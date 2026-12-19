package pe.com.mympromefar.app_inventario.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by Edward on 07/02/2018.
 */

public class Fechas {
    public static String toString(Date fecha){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return dateFormat.format(fecha);
    }
    public static String toDateString(Date fecha){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(fecha);
    }

    public static Date toDate(String fecha){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return dateFormat.parse(fecha);
        } catch (ParseException e) {
            return null;
        }
    }
}
