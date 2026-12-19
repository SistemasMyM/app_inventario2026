package pe.com.mympromefar.app_inventario.localdb;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * Created by Edward on 30/01/2018.
 */
public class DbHelper extends SQLiteOpenHelper {

    // Se incrementa porque cambió la estructura de la tabla sesiones
    public static final int DATABASE_VERSION = 3;

    public static final String DATABASE_NAME = "sistemaAlmacen.db";

    private static final String TYPE_TXT = " TEXT";
    private static final String TYPE_INT = " INT";
    private static final String TYPE_DEC = " REAL";
    private static final String SEP = ",";

    private static final String CREATE_Sesiones =
            "CREATE TABLE " + Cntrct.Sesion.TBL_NAME + " (" +
                    Cntrct.Sesion._ID + " INTEGER PRIMARY KEY," +
                    Cntrct.Sesion.COL_ALM  + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_BSES + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_CNL  + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_FINI + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_NIGV + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_UNI  + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_LOGI + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_VEN  + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_ZON  + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_USU  + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_BEDI + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_DEV  + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_FFIN + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_CUSR + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_BCAM + TYPE_INT + SEP +
                    Cntrct.Sesion.COL_CNALM + TYPE_TXT + SEP +
                    Cntrct.Sesion.COL_TIPO + TYPE_INT +
                    " ); ";

    private static final String CREATE_Parametros =
            "CREATE TABLE " + Cntrct.Params.TBL_NAME + " (" +
                    Cntrct.Params._ID + " INTEGER PRIMARY KEY," +
                    Cntrct.Params.COL_ALIAS + TYPE_TXT + SEP +
                    Cntrct.Params.COL_BACT + TYPE_INT + SEP +
                    Cntrct.Params.COL_CVAL + TYPE_TXT + SEP +
                    Cntrct.Params.COL_DVAL + TYPE_DEC + SEP +
                    Cntrct.Params.COL_FORM + TYPE_TXT + SEP +
                    Cntrct.Params.COL_ISES + TYPE_INT + SEP +
                    Cntrct.Params.COL_DFEC + TYPE_TXT + SEP +
                    Cntrct.Params.COL_NVAL + TYPE_INT +
                    " ); ";

    private static final String SQL_DROP_SESION =
            "DROP TABLE IF EXISTS " + Cntrct.Sesion.TBL_NAME + ";";

    private static final String SQL_DROP_PARAMS =
            "DROP TABLE IF EXISTS " + Cntrct.Params.TBL_NAME + ";";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d("DB", CREATE_Sesiones);
        db.execSQL(CREATE_Sesiones);

        Log.d("DB", CREATE_Parametros);
        db.execSQL(CREATE_Parametros);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        Log.d("DB", "Actualizando BD: " + oldVersion + " -> " + newVersion);

        db.execSQL(SQL_DROP_SESION);
        db.execSQL(SQL_DROP_PARAMS);

        onCreate(db);
    }

    public void onDelete(SQLiteDatabase db) {
        db.execSQL(SQL_DROP_SESION);
        db.execSQL(SQL_DROP_PARAMS);

        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}