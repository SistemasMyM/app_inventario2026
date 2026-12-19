package pe.com.mympromefar.app_inventario.localdb;

import android.provider.BaseColumns;

/**
 * Created by Edward on 30/01/2018.
 */
public class Cntrct {
    private Cntrct() {}

    public static class Sesion implements BaseColumns {
        public static final String TBL_NAME = "sesiones";
        public static final String COL_LOGI = "LOGIN";
        public static final String COL_TIPO = "IDTIPO";
        public static final String COL_CUSR = "CNOMUSUARIO";
        public static final String COL_UNI  = "IDUNIDAD";
        public static final String COL_ALM  = "IDALMACEN";
        public static final String COL_CNL  = "IDCANAL";
        public static final String COL_ZON  = "IDZONA";
        public static final String COL_VEN  = "IDVENDEDOR";
        public static final String COL_NIGV = "NIGV";
        public static final String COL_FINI = "FECHAINICIO";
        public static final String COL_FFIN = "FECHAFIN";
        public static final String COL_BSES = "BMANTSESION";
        public static final String COL_BEDI = "BEDITA";
        public static final String COL_USU  = "IDUSUARIO";
        public static final String COL_DEV  = "IDDEVICE";
        public static final String COL_BCAM = "BCAMARA";
        public static final String COL_CNALM = "CNOMALMACEN";
    }
    public static class Params implements BaseColumns {
        public static final String TBL_NAME = "parametros";
        public static final String COL_ISES = "IDSESION";
        public static final String COL_FORM = "FORMULARIO";
        public static final String COL_ALIAS= "ALIAS";
        public static final String COL_CVAL = "CVALOR";
        public static final String COL_NVAL = "NVALOR";
        public static final String COL_DVAL = "DVALOR";
        public static final String COL_BACT = "BACTIVO";
        public static final String COL_DFEC = "FECHAREGISTRO";
    }

}
