package pe.com.mympromefar.app_inventario.util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

/**
 * Created by usuario on 08/02/2018.
 */
public class Dia {

    private static List<String> listaDiaSemana = new ArrayList<String>() {
        {
            add("DOMINGO");
            add("LUNES");
            add("MARTES");
            add("MIERCOLES");
            add("JUEVES");
            add("VIERNES");
            add("SABADO");
        }
    };
    private static GregorianCalendar date1 = new GregorianCalendar();
    private static GregorianCalendar date2 = new GregorianCalendar();

    public static Date sumarDias(Date dfecha, Integer ndias) {
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(dfecha);
        calendario.add(Calendar.DAY_OF_MONTH, ndias);
        return calendario.getTime();
    }

    public static List<Date> listaFechas(Date fecha1, Date fecha2) {
        List<Date> listaFechas = new ArrayList<>();

        Calendar calendario = Calendar.getInstance();

        while (fecha1.compareTo(fecha2) <= 0) {
            listaFechas.add(fecha1);
            calendario.setTime(fecha1);
            calendario.add(Calendar.DAY_OF_YEAR, 1);
            fecha1 = calendario.getTime();
        }
        return listaFechas;
    }

    public static Date sumarMinutos(Date dfecha1, Integer minutos) {
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(dfecha1);
        calendario.add(Calendar.MINUTE, minutos);
        return calendario.getTime();
    }

    public static Date sumarMinutos(Date dfecha1, Date dfecha2) {
        Calendar calendario1 = Calendar.getInstance();
        calendario1.setTime(dfecha1);
        int ano= calendario1.get(Calendar.YEAR);
        int mes= calendario1.get(Calendar.MONTH);
        int dia= calendario1.get(Calendar.DAY_OF_MONTH);
        calendario1.setTime(dfecha2);
        int hora= calendario1.get(Calendar.HOUR_OF_DAY);
        int minuto= calendario1.get(Calendar.MINUTE);


        Calendar calendario = Calendar.getInstance();
        calendario.set(ano, mes, dia, hora, minuto,0);
        return calendario.getTime();
    }

    public static int dias(Date fecha1, Date fecha2) {
        int dias = 0;

        date1.setTime(fecha1);
        date2.setTime(fecha2);

        if (date1.get(Calendar.YEAR) == date2.get(Calendar.YEAR)) {
            dias = date2.get(Calendar.DAY_OF_YEAR) - date1.get(Calendar.DAY_OF_YEAR);
        } else {
            /*
             * SI ESTAMOS EN DISTINTO ANYO COMPROBAMOS QUE EL ANYO DEL DATEINI
             * NO SEA BISIESTO SI ES BISIESTO SON 366 DIAS EL ANYO SINO SON 365
             */
            int diasAnyo = date1.isLeapYear(date1.get(Calendar.YEAR)) ? 366 : 365;

            /*
             * CALCULAMOS EL RANGO DE ANYOS
             */
            int rangoAnyos = date2.get(Calendar.YEAR) - date1.get(Calendar.YEAR);

            /*
             * CALCULAMOS EL RANGO DE DIAS QUE HAY
             */
            dias = (rangoAnyos * diasAnyo) + (date2.get(Calendar.DAY_OF_YEAR) - date1.get(Calendar.DAY_OF_YEAR));

        }

        return dias;
    }

    public static int años(Date fecha1, Date fecha2) {
        int dias = 0;
        int años = 0;
        date1.setTime(fecha1);
        date2.setTime(fecha2);

        if (date1.get(Calendar.YEAR) == date2.get(Calendar.YEAR)) {
            dias = date2.get(Calendar.DAY_OF_YEAR) - date1.get(Calendar.DAY_OF_YEAR);

            int diasAnyo = date1.isLeapYear(date1.get(Calendar.YEAR)) ? 366 : 365;

            años = dias / diasAnyo;
        } else {
            /*
             * SI ESTAMOS EN DISTINTO ANYO COMPROBAMOS QUE EL ANYO DEL DATEINI
             * NO SEA BISIESTO SI ES BISIESTO SON 366 DIAS EL ANYO SINO SON 365
             */
            int diasAnyo = date1.isLeapYear(date1.get(Calendar.YEAR)) ? 366 : 365;

            /*
             * CALCULAMOS EL RANGO DE ANYOS
             */
            int rangoAnyos = date2.get(Calendar.YEAR) - date1.get(Calendar.YEAR);

            /*
             * CALCULAMOS EL RANGO DE DIAS QUE HAY
             */
            dias = (rangoAnyos * diasAnyo) + (date2.get(Calendar.DAY_OF_YEAR) - date1.get(Calendar.DAY_OF_YEAR));

            años = dias / diasAnyo;
        }

        return años;
    }

    public static String diaSemana(int index) {
        return listaDiaSemana.get(index);
    }


    public static Date ultimoDiaMes(Date dfecha){
        Calendar cal= Calendar.getInstance();
        cal.setTime(dfecha);
        cal.set(cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.getActualMaximum(Calendar.DAY_OF_MONTH),cal.getMaximum(Calendar.HOUR_OF_DAY),cal.getMaximum(Calendar.MINUTE),cal.getMaximum(Calendar.SECOND));
        return cal.getTime();
    }

    public static Date primerDiaMes(Date dfecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(dfecha);
        cal.set(cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.getActualMinimum(Calendar.DAY_OF_MONTH),cal.getMinimum(Calendar.HOUR_OF_DAY),cal.getMinimum(Calendar.MINUTE),cal.getMinimum(Calendar.SECOND));
        return cal.getTime();
    }


    public static Date primerDiaAnio(Date dfecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(dfecha);
        cal.set(cal.get(Calendar.YEAR),cal.getActualMinimum(Calendar.MONTH),cal.getActualMinimum(Calendar.DAY_OF_MONTH),cal.getMinimum(Calendar.HOUR_OF_DAY),cal.getMinimum(Calendar.MINUTE),cal.getMinimum(Calendar.SECOND));
        return cal.getTime();
    }


}
