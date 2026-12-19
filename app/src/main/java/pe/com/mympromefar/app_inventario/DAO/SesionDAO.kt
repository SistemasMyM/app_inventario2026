package pe.com.mympromefar.app_inventario.DAO

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import pe.com.mympromefar.app_inventario.localdb.Cntrct
import pe.com.mympromefar.app_inventario.util.Fechas
import pe.com.mympromefar.app_inventario.DTO.Parametro
import pe.com.mympromefar.app_inventario.DTO.Sesion
import pe.com.mympromefar.app_inventario.conexion.Ctts
import java.util.Date

/**
 * Created by Edward on 07/02/2018 and modified by Flavio in 2022.
 */
object SesionDAO {
    @JvmStatic
    fun SesionesAllColumns(db: SQLiteDatabase) {
        val projection = arrayOf(
            Cntrct.Sesion._ID,
            Cntrct.Sesion.COL_BSES,
            Cntrct.Sesion.COL_UNI,
            Cntrct.Sesion.COL_ALM,
            Cntrct.Sesion.COL_ZON,
            Cntrct.Sesion.COL_VEN,
            Cntrct.Sesion.COL_LOGI,
            Cntrct.Sesion.COL_CNL,
            Cntrct.Sesion.COL_FFIN,
            Cntrct.Sesion.COL_FINI,
            Cntrct.Sesion.COL_NIGV,
            Cntrct.Sesion.COL_DEV,
            Cntrct.Sesion.COL_USU,
            Cntrct.Sesion.COL_CUSR,
            Cntrct.Sesion.COL_BCAM,
            Cntrct.Sesion.COL_TIPO
        )
        Log.d("BD", "filtros")
        val sortOrder = Cntrct.Sesion.COL_ALM + " DESC"
        Log.d("BD", "consultando")
        val c = db.query(
            Cntrct.Sesion.TBL_NAME,
            projection,
            null, null, null, null,
            sortOrder
        )
        if (c.moveToFirst()) {
            while (!c.isAfterLast()) {
                var line = ""
                for (i in 0 until c.columnCount) {
                    line += "${c.getColumnName(i)}:"
                    when (c.getType(i)) {
                        Cursor.FIELD_TYPE_BLOB -> c.getBlob(i)
                        Cursor.FIELD_TYPE_FLOAT -> line += c.getLong(i)
                        Cursor.FIELD_TYPE_INTEGER -> line += c.getInt(i)
                        Cursor.FIELD_TYPE_NULL -> line += "null"
                        Cursor.FIELD_TYPE_STRING -> line += c.getString(i)
                    }
                    line += ","
                }
                Log.d("linea", line)
                c.moveToNext()
            }
        }
        Log.d("BD", "cerrando cursor")
        c.close()
        Log.d("BD", "consulta terminada")
    }

    @JvmStatic
    fun SesionesByActivaAllColumns(db: SQLiteDatabase): Int {
        var res = 0
        Log.d("BD", "inicializacion columnas")
        val projection = arrayOf(
            Cntrct.Sesion._ID,
            Cntrct.Sesion.COL_BSES,
            Cntrct.Sesion.COL_UNI,
            Cntrct.Sesion.COL_ALM,
            Cntrct.Sesion.COL_ZON,
            Cntrct.Sesion.COL_VEN,
            Cntrct.Sesion.COL_LOGI,
            Cntrct.Sesion.COL_CNL,
            Cntrct.Sesion.COL_FFIN,
            Cntrct.Sesion.COL_FINI,
            Cntrct.Sesion.COL_NIGV,
            Cntrct.Sesion.COL_DEV,
            Cntrct.Sesion.COL_USU,
            Cntrct.Sesion.COL_CUSR,
            Cntrct.Sesion.COL_BCAM,
            Cntrct.Sesion.COL_TIPO
        )
        Log.d("BD", "filtros")
        val selection = "${Cntrct.Sesion.COL_BSES} = ? OR ? between ${Cntrct.Sesion.COL_FINI} AND ${Cntrct.Sesion.COL_FFIN}"
        val selectionArgs = arrayOf("1", Fechas.toString(Date()))
        val sortOrder = "${Cntrct.Sesion.COL_FINI} DESC"
        Log.d("BD", "consultando")
        val c = db.query(
            Cntrct.Sesion.TBL_NAME,
            projection,
            selection,
            selectionArgs,
            null, null,
            sortOrder
        )
        if (c.moveToFirst()) {
            while (!c.isAfterLast()) {
                res++
                c.moveToNext()
            }
        }
        Log.d("BD", "cerrando cursor")
        c.close()

        Log.d("BD", "consulta terminada")
        return res
    }

    @JvmStatic
    fun SesionByActivaAllColumns(db: SQLiteDatabase): Sesion? {
        var res: Sesion? = null
        Log.d("BD", "inicializacion columnas")
        val projection = arrayOf(
            Cntrct.Sesion._ID, Cntrct.Sesion.COL_BSES,
            Cntrct.Sesion.COL_UNI, Cntrct.Sesion.COL_ALM,
            Cntrct.Sesion.COL_ZON, Cntrct.Sesion.COL_VEN,
            Cntrct.Sesion.COL_LOGI, Cntrct.Sesion.COL_CNL,
            Cntrct.Sesion.COL_FFIN, Cntrct.Sesion.COL_FINI,
            Cntrct.Sesion.COL_NIGV, Cntrct.Sesion.COL_USU,
            Cntrct.Sesion.COL_BEDI, Cntrct.Sesion.COL_DEV,
            Cntrct.Sesion.COL_CUSR, Cntrct.Sesion.COL_BCAM,
            Cntrct.Sesion.COL_CNALM, Cntrct.Sesion.COL_TIPO
        )
        Log.d("BD", "filtros")
        val selection = "${Cntrct.Sesion.COL_BSES} = ? OR ? between ${Cntrct.Sesion.COL_FINI} AND ${Cntrct.Sesion.COL_FFIN}"
        val selectionArgs = arrayOf("1", Fechas.toString(Date()))
        val sortOrder = "${Cntrct.Sesion.COL_FINI} DESC"
        Log.d("BD", "consultando")
        val c = db.query(
            Cntrct.Sesion.TBL_NAME,
            projection,
            selection,
            selectionArgs,
            null, null,
            sortOrder
        )
        if (c.moveToFirst()) {
            res = Sesion().apply {
                id = c.getInt(0)
                bsesion = c.getInt(1) == 1
                idunidad = c.getInt(2)
                idalmacen = c.getInt(3)
                idzona = c.getInt(4)
                idvendedor = c.getInt(5)
                clogin = c.getString(6)
                idcanal = c.getInt(7)
                nigv = c.getLong(10)
                idusuario = c.getInt(11)
                bedita = c.getInt(12) == 1
                iddevice = c.getString(13)
                cnomusuario = c.getString(14)
                bcamara = c.getInt(15) == 1
                cnomalmacen = c.getString(16)
                idtipo = c.getInt(17)
            }
        }
        if (res == null) {
            Log.d("BD", "Sesion no encontrada")
        } else {
            Log.d("BD", res.toString())
        }
        Log.d("BD", "cerrando cursor")
        c.close()
        Log.d("BD", "consulta terminada")
        return res
    }

    @JvmStatic
    fun clearSesionesPermanentes(db: SQLiteDatabase) {
        db.execSQL("UPDATE ${Cntrct.Sesion.TBL_NAME} SET ${Cntrct.Sesion.COL_BSES} = 0;")
    }

    @JvmStatic
    fun clearSesionesTemporales(db: SQLiteDatabase) {
        db.execSQL(
            "UPDATE ${Cntrct.Sesion.TBL_NAME} SET ${Cntrct.Sesion.COL_FFIN} = '' " +
                    "WHERE '${Fechas.toString(Date())}' between ${Cntrct.Sesion.COL_FINI} AND ${Cntrct.Sesion.COL_FFIN}"
        )
    }

    @JvmStatic
    fun ParamCountByActiva(db: SQLiteDatabase): Int {
        var res = 0
        Log.d("BD", "inicializacion columnas")
        val projection = arrayOf(Cntrct.Params._ID)
        Log.d("BD", "filtros")
        val selection = "${Cntrct.Params.COL_BACT} = 1"
        Log.d("BD", "consultando")
        val c = db.query(
            Cntrct.Params.TBL_NAME,
            projection,
            selection,
            null, null, null,
            null
        )
        if (c.moveToFirst()) {
            while (!c.isAfterLast()) {
                res++
                c.moveToNext()
            }
        }
        Log.d("BD", "cerrando cursor")
        c.close()

        Log.d("BD", "consulta terminada")
        return res
    }

    @JvmStatic
    fun ParamByActivaAllColumns(db: SQLiteDatabase): Parametro? {
        var res: Parametro? = null
        Log.d("BD", "PARAMS inicializacion columnas")
        val projection = arrayOf(
            Cntrct.Params._ID, Cntrct.Params.COL_ALIAS,
            Cntrct.Params.COL_BACT, Cntrct.Params.COL_CVAL,
            Cntrct.Params.COL_DFEC, Cntrct.Params.COL_DVAL,
            Cntrct.Params.COL_FORM, Cntrct.Params.COL_ISES,
            Cntrct.Params.COL_NVAL
        )
        Log.d("BD", "filtros")
        val selection = "${Cntrct.Params.COL_BACT} = 1"
        Log.d("BD", "consultando")
        val c = db.query(
            Cntrct.Params.TBL_NAME,
            projection,
            selection,
            null, null, null,
            null
        )
        if (c.moveToFirst()) {
            res = Parametro().apply {
                id = c.getInt(0)
                alias = c.getString(1)
                bactivo = c.getInt(2) != 0
                cvalue = c.getString(3)
                dvalue = c.getFloat(5)
                form = c.getString(6)
                idsesion = c.getInt(7)
                nvalue = c.getInt(8)
            }
        }
        Log.d("BD", "cerrando cursor")
        c.close()

        Log.d("BD", "PARAMS consulta terminada")
        return res
    }

    @JvmStatic
    fun ParamByActivaAllColumns(db: SQLiteDatabase, paramname: String): Parametro? {
        var res: Parametro? = null
        Log.d("BD", "PARAMS inicializacion columnas")
        val projection = arrayOf(
            Cntrct.Params._ID, Cntrct.Params.COL_ALIAS,
            Cntrct.Params.COL_BACT, Cntrct.Params.COL_CVAL,
            Cntrct.Params.COL_DFEC, Cntrct.Params.COL_DVAL,
            Cntrct.Params.COL_FORM, Cntrct.Params.COL_ISES,
            Cntrct.Params.COL_NVAL
        )
        Log.d("BD", "filtros")
        val selection = "${Cntrct.Params.COL_BACT} = 1 and ${Cntrct.Params.COL_ALIAS} = '$paramname'"
        Log.d("BD", "consultando")
        val c = db.query(
            Cntrct.Params.TBL_NAME,
            projection,
            selection,
            null, null, null,
            null
        )
        if (c.moveToFirst()) {
            res = Parametro().apply {
                id = c.getInt(0)
                alias = c.getString(1)
                bactivo = c.getInt(2) != 0
                cvalue = c.getString(3)
                dvalue = c.getFloat(5)
                form = c.getString(6)
                idsesion = c.getInt(7)
                nvalue = c.getInt(8)
            }
        }
        Log.d("BD", "cerrando cursor")
        c.close()

        Log.d("BD", "PARAMS consulta terminada")
        return res
    }

    @JvmStatic
    fun clearParam(db: SQLiteDatabase) {
        db.execSQL("UPDATE ${Cntrct.Params.TBL_NAME} SET ${Cntrct.Params.COL_BACT} = 0;")
    }

    @JvmStatic
    fun clearParam(db: SQLiteDatabase, paramname: String) {
        db.execSQL("UPDATE ${Cntrct.Params.TBL_NAME} SET ${Cntrct.Params.COL_BACT} = 0 WHERE ${Cntrct.Params.COL_ALIAS} = '$paramname';")
    }

    @JvmStatic
    fun actualizaSesionById(db: SQLiteDatabase, id: Int, bcamara: Boolean) {
        db.execSQL("UPDATE ${Cntrct.Sesion.TBL_NAME} SET ${Cntrct.Sesion.COL_BCAM} = ${if (bcamara) 1 else 0} WHERE ${Cntrct.Sesion._ID} = '$id';")
    }

    @JvmStatic
    fun insertParam(db: SQLiteDatabase, idcliente: Int, formulario: String, idsesion: Int) {
        Log.d("BD", "INSERTANDO $idcliente")
        val values = ContentValues().apply {
            put(Cntrct.Params.COL_ALIAS, Ctts.Param.IDCLI)
            put(Cntrct.Params.COL_BACT, 1)
            put(Cntrct.Params.COL_NVAL, idcliente)
            put(Cntrct.Params.COL_DFEC, Fechas.toString(Date()))
            put(Cntrct.Params.COL_FORM, formulario)
            put(Cntrct.Params.COL_ISES, idsesion)
        }
        db.insert(Cntrct.Params.TBL_NAME, null, values)

    }

    @JvmStatic
    fun insertParam(db: SQLiteDatabase, id: Int, formulario: String, idsesion: Int, paramname: String) {
        Log.d("BD", "INSERTANDO -----> $paramname:$id")
        val values = ContentValues().apply {
            put(Cntrct.Params.COL_ALIAS, paramname)
            put(Cntrct.Params.COL_BACT, 1)
            put(Cntrct.Params.COL_NVAL, id)
            put(Cntrct.Params.COL_DFEC, Fechas.toString(Date()))
            put(Cntrct.Params.COL_FORM, formulario)
            put(Cntrct.Params.COL_ISES, idsesion)
        }
        db.insert(Cntrct.Params.TBL_NAME, null, values)

    }

    @JvmStatic
    fun insertParam(db: SQLiteDatabase, valorcadena: String, formulario: String, idsesion: Int, paramname: String) {
        Log.d("BD", "INSERTANDO $valorcadena")
        val values = ContentValues().apply {
            put(Cntrct.Params.COL_ALIAS, paramname)
            put(Cntrct.Params.COL_BACT, 1)
            put(Cntrct.Params.COL_CVAL, valorcadena)
            put(Cntrct.Params.COL_DFEC, Fechas.toString(Date()))
            put(Cntrct.Params.COL_FORM, formulario)
            put(Cntrct.Params.COL_ISES, idsesion)
        }
        db.insert(Cntrct.Params.TBL_NAME, null, values)

    }
}