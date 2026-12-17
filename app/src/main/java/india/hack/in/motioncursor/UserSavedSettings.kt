package india.hack.`in`.motioncursor

import android.content.Context
import android.content.SharedPreferences
import androidx.core.flagging.Flags

object UserSavedSettings {

     private const val pref_name = "usersettings"

     private lateinit var prefrences: SharedPreferences

    fun init(context: Context){
        prefrences = context.applicationContext.getSharedPreferences(pref_name, Context.MODE_PRIVATE )


    }

    fun saveSpeed(key: String,value: Float){
        prefrences.edit().putFloat(key,value).apply()
    }
    fun getSpeed(key: String): Float{
        return prefrences.getFloat(key,0.75f)
    }
    fun saveSmooth(key: String,value: Float){
        prefrences.edit().putFloat(key,value).apply()
    }
    fun getSmoothValue(key: String): Float{
        return prefrences.getFloat(key,0.15f);
    }
    fun save_cursorSize(key: String,value: Int){
        prefrences.edit().putInt(key,value).apply()
    }
    fun getCursorSize(key: String): Int{
        return prefrences.getInt(key,22)
    }


}