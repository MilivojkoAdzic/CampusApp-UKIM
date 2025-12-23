package com.example.campusaplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CampusDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "CampusDB.db"

        private const val DATABASE_VERSION = 5


        const val TABLE_LOCATIONS = "locations"
        const val TABLE_USERS = "users"


        const val COL_USER_ID = "id"
        const val COL_USER_EMAIL = "email"
        const val COL_USER_PASS = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createLocations = ("CREATE TABLE " + TABLE_LOCATIONS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, "
                + "category TEXT, "
                + "description TEXT, "
                + "latitude REAL, "
                + "longitude REAL, "
                + "address TEXT, "
                + "phone TEXT, "
                + "working_hours TEXT, "
                + "website TEXT, " // <--- НОВО ПОЛЕ ЗА ВЕБСАЈТ
                + "is_favorite INTEGER)")

        db.execSQL(createLocations)

        val createUsers = ("CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_EMAIL + " TEXT, "
                + COL_USER_PASS + " TEXT)")

        db.execSQL(createUsers)

        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {

        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOCATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }


    fun registerUser(email: String, pass: String): Boolean {
        val values = ContentValues()
        values.put(COL_USER_EMAIL, email)
        values.put(COL_USER_PASS, pass)
        return this.writableDatabase.insert(TABLE_USERS, null, values) != -1L
    }

    fun checkUser(email: String, pass: String): Boolean {
        val cursor = this.readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COL_USER_EMAIL = ? AND $COL_USER_PASS = ?",
            arrayOf(email, pass)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }



    private fun insertInitialData(db: SQLiteDatabase) {
        // Помошна функција за прегледност
        fun addLoc(name: String, cat: String, desc: String, lat: Double, lon: Double, addr: String, ph: String, hours: String, web: String) {
            val values = ContentValues()
            values.put("name", name)
            values.put("category", cat) // Внимавај категориите да се исти како во Спинерот
            values.put("description", desc)
            values.put("latitude", lat)
            values.put("longitude", lon)
            values.put("address", addr)
            values.put("phone", ph)
            values.put("working_hours", hours)
            values.put("website", web)
            values.put("is_favorite", 0)
            db.insert(TABLE_LOCATIONS, null, values)
        }


        addLoc(
            "ФИНКИ - Служба",
            "Услуги", // Студентски прашања спаѓаат во услуги
            "Студентски прашања и администрација на ФИНКИ (Барака 1).",
            42.00414131703267, 21.409492933721342,
            "Руѓер Бошковиќ бб",
            "+389 2 3099 191",
            "09:00 - 15:00",
            "https://www.finki.ukim.mk"
        )
        addLoc(
            "ТМФ / ФИНКИ Зграда",
            "Факултети",
            "Технолошко-металуршки факултет и простории кои што ги користат студентите на ФИНКИ.",
            42.00485290728929, 21.409874343990097,
            "Руѓер Бошковиќ 16",
            "+389 2 3088 200",
            "08:00 - 20:00",
            "https://www.tmf.ukim.mk"
        )

        addLoc(
            "Спортска Сала ФЕИТ",
            "Останато",
            "Спортска Сала за Физичко.",
            42.00417216680266, 21.40875862378286,
            "Руѓер Бошковиќ бб",
            "/",
            "08:00 - 20:00",
            ""
        )

        addLoc(
            "ФЕИТ ",
            "Факултети",
            "Зграда која што ја делат Електротехнички и Машински факултет. Главна зграда и лаборатории.",
            42.00491541112842, 21.40811568032092,
            "Руѓер Бошковиќ 18",
            "+389 2 3099 150",
            "07:00 - 19:00",
            "https://feit.ukim.edu.mk"
        )

        addLoc(
            "Машински факултет ",
            "Факултети",
            "Зграда која што ја делат Електротехнички и Машински факултет. Главна зграда и лаборатории.",
            42.0048277132438, 21.408598916930128,
            "Руѓер Бошковиќ 18",
            "+389 2 309 9200",
            "07:00 - 19:00",
            "https://www.mf.ukim.edu.mk/"
        )

        addLoc(
            "ФЕИТ Служба",
            "Услуги",
            "Студентска служба на ФЕИТ, се наоѓа на 3ти кат во зградата на ФЕИТ/МФС",
            42.00501957203261, 21.408283232690206,
            "Руѓер Бошковиќ бб",
            "/",
            "12:00 - 15:00",
            "https://feit.ukim.edu.mk"
        )

        addLoc(
            "Машински факултет Служба",
            "Услуги",
            "Студентска служба на Машински, се наоѓа на 2ти кат во зградата на ФЕИТ/МФС",
            42.00506507450387, 21.408198004980456,
            "Руѓер Бошковиќ бб",
            "/",
            "12:00 - 15:00",
            "https://www.mf.ukim.edu.mk/"
        )


        addLoc(
            "Анекс на ФЕИТ",
            "Останато",
            "Анексот на ФЕИТ",
            42.004591745395494, 21.408055338546745,
            "Руѓер Бошковиќ 18",
            "/",
            "08:00 - 19:00",
            ""
        )



        addLoc(
            "Правен „Јустинијан Први“",
            "Факултети",
            "Правен факултет во рамки на универзитетскиот кампус.",
            41.999745739721945, 21.44311826692214,
            "Бул. Гоце Делчев 9Б",
            "+389 2 3117 244",
            "08:00 - 16:00",
            "https://pf.ukim.edu.mk"
        )
        addLoc(
            "Економски Факултет",
            "Факултети",
            "Економски факултет - Скопје.",
            42.00090329373964, 21.443161029187,
            "Бул. Гоце Делчев 9В",
            "+389 2 3286 800",
            "08:00 - 16:00",
            "https://www.eccf.ukim.edu.mk"
        )
        addLoc(
            "Филолошки „Блаже Конески“",
            "Факултети",
            "Филолошки факултет.",
            42.00038697758492, 21.44412474044228,
            "Бул. Гоце Делчев 9А",
            "+389 2 3240 400",
            "08:00 - 16:00",
            "https://flf.ukim.edu.mk"
        )


        addLoc(
            "Архитектонски Факултет",
            "Факултети",
            "Факултет за Архитектура.",
            41.99998534881665, 21.41933281244068,
            "Бул. Партизански Одреди 24",
            "+389 2 3116 366",
            "08:00 - 18:00",
            "https://arh.ukim.edu.mk"
        )
        addLoc(
            "Градежен Факултет",
            "Факултети",
            "Градежен факултет - Скопје.",
            41.99969873051495, 21.41913433280558,
            "Бул. Партизански Одреди 24",
            "+389 2 3116 066",
            "08:00 - 18:00",
            "https://gf.ukim.edu.mk"
        )


        addLoc(
            "ПМФ - Природно Математички",
            "Факултети",
            "Природно-математички факултет (Биологија, Хемија, Физика, Математика).",
            42.00316262318528, 21.449884883930928,
            "Архимедова 3",
            "+389 2 3249 999",
            "08:00 - 16:00",
            "https://www.pmf.ukim.edu.mk"
        )


        addLoc(
            "Медицински Факултет",
            "Факултети",
            "Медицински факултет и деканат.",
            41.98850, 21.42300,
            "50-та Дивизија 6",
            "+389 2 3112 333",
            "08:00 - 16:00",
            "https://medf.ukim.edu.mk"
        )


        addLoc(
            "СД „Гоце Делчев“",
            "Студентски домови",
            "Најголемиот студентски дом во Скопје, во населба Карпош",
            41.99901624093436, 21.389728077058336,
            "Московска бб",
            "/",
            "24/7",
            "https://dsdskopje.mk"
        )
        addLoc(
            "СД „Стив Наумов“",
            "Студентски домови",
            "Студентски дом во населба Автокоманда.",
            42.001485745611966, 21.456893383436466,
            "Архимедова бб",
            "/",
            "24/7",
            ""
        )
        addLoc(
            "СД „Кузман Јосифовски Питу“",
            "Студентски домови",
            "Студентски дом во центарот на градот.",
            41.9958659077831, 21.424100177622346,
            "Крсте Мисирков бб",
            "/",
            "24/7",
            ""
        )

        addLoc(
            "СД „Пелагонија“",
            "Студентски домови",
            "Студентски дом во Кисела Вода.",
            41.98078896262978, 21.438160131300588,
            "Божидар Аџија, Скопје 1000",
            "/",
            "24/7",
            ""
        )


        addLoc(
            "Библиотека ФЕИТ/Машински",
            "Читални",
            "Централна библиотека и читална на техничките факултети. се наоѓа во зградата на ФЕИТ/МФС на приземје",
            42.00508121684994, 21.408651397179295,
            "Руѓер Бошковиќ 18",
            "/",
            "08:00 - 20:00",
            ""
        )
        addLoc(
            "Студентско Бифе (Технички)",
            "Храна",
            "Бифе за исхрана на студенти во техничкиот кампус, се наоѓа на страна од задниот влез на зградата",
            42.00517568165431, 21.408188429736196,
            "Руѓер Бошковиќ бб",
            "/",
            "08:00 - 19:00",
            ""
        )
        addLoc(
            "Градска библиотека „Браќа Миладиновци",
            "Читални",
            "Градска читална.",
            41.99971608282541, 21.420132553948996,
            "/",
            "+389 2 3162 544",
            "24/7",
            ""
        )

        addLoc(
            "Читална Студентски - Гоце Делчев",
            "Читални",
            "Читална која што се наоѓа на 6ти спрат во Б блок.",
            41.998913072855736, 21.39029235605735,
            "Московска бб",
            "/",
            "24/7",
            ""
        )

        addLoc(
            "Читална Студентски - Пелагонија ",
            "Читални",
            "Читална која што се наоѓа во студентскиот дом Пелагонија .",
            41.98077373819882, 21.438146793610453,
            "Божидар Аџија, Скопје 1000",
            "/",
            "24/7",
            ""
        )

        addLoc(
            "Кафе Бар - Читална",
            "Останато",
            "Студентски кафе бар со приступачни цени за студенти , се наоѓа на 6ти спрат во студентскиот дом Гоце Делчев А Блок.",
            41.998963938838166, 21.389836820546655,
            "Московска ББ",
            "/",
            "09:00 - 23:00 ",
            ""
        )


        addLoc(
            "Студентски Парк Карпош",
            "Останато",
            "Паркот помеѓу техничките факултетите, популарно место за пауза.",
            41.99976080011374, 21.42011323819155,
            "Руѓер Бошковиќ бб",
            "/",
            "24/7",
            ""
        )

        addLoc(
            "Мачињата-Скрипти",
            "Останато", // Ова порано можеби беше „Кампуси“, сега е „Останато“
            "Место каде што ги има сите можни скрипти за ФЕИТ/МФС/ТМФ.",
            42.00331775932598, 21.408001316989264,
            "Руѓер Бошковиќ бб",
            "/",
            "09:00 - 19:00",
            ""
        )

    }

    fun getAllLocations(): List<CampusLocation> {
        return getLocationsQuery("SELECT * FROM $TABLE_LOCATIONS")
    }


    fun getFavoriteLocations(): List<CampusLocation> {
        return getLocationsQuery("SELECT * FROM $TABLE_LOCATIONS WHERE is_favorite = 1")
    }

    private fun getLocationsQuery(query: String): List<CampusLocation> {
        val list = ArrayList<CampusLocation>()
        val cursor = this.readableDatabase.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                // 4. СМЕНЕТО: Читање на новата колона
                // Индексите се поместени:
                // 0:id, 1:name, 2:cat, 3:desc, 4:lat, 5:lon, 6:addr, 7:phone, 8:working_hours, 9:website, 10:is_favorite

                val loc = CampusLocation(
                    id = cursor.getInt(0),
                    name = cursor.getString(1),
                    category = cursor.getString(2),
                    description = cursor.getString(3),
                    latitude = cursor.getDouble(4),
                    longitude = cursor.getDouble(5),
                    address = cursor.getString(6),
                    phone = cursor.getString(7),
                    workingHours = cursor.getString(8),
                    websiteUrl = cursor.getString(9), // <--- Читаме Website
                    isFavorite = cursor.getInt(10) == 1 // Сега е на индекс 10
                )
                list.add(loc)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun toggleFavorite(id: Int, isFav: Boolean) {
        val values = ContentValues()
        values.put("is_favorite", if (isFav) 1 else 0)
        this.writableDatabase.update(TABLE_LOCATIONS, values, "id = ?", arrayOf(id.toString()))
    }


    fun updateLocation(
        id: Int,
        name: String,
        cat: String,
        desc: String,
        lat: Double,
        lon: Double,
        addr: String,
        ph: String,
        hours: String,
        web: String
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put("name", name)
        values.put("category", cat)
        values.put("description", desc)
        values.put("latitude", lat)
        values.put("longitude", lon)
        values.put("address", addr)
        values.put("phone", ph)
        values.put("working_hours", hours)
        values.put("website", web)


        val result = db.update(TABLE_LOCATIONS, values, "id = ?", arrayOf(id.toString()))
        return result > 0
    }


    fun addUserLocation(
        name: String,
        cat: String,
        desc: String,
        lat: Double,
        lon: Double,
        addr: String,
        ph: String,
        hours: String = "09:00 - 17:00",
        web: String = ""
    ): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put("name", name)
        values.put("category", cat)
        values.put("description", desc)
        values.put("latitude", lat)
        values.put("longitude", lon)
        values.put("address", addr)
        values.put("phone", ph)
        values.put("working_hours", hours)
        values.put("website", web) // Запишуваме
        values.put("is_favorite", 0)

        val result = db.insert(TABLE_LOCATIONS, null, values)
        return result != -1L
    }
}