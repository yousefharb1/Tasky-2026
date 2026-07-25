package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "HomeCareDB";
    private static final int DATABASE_VERSION = 3;

    // Users table
    private static final String TABLE_USERS = "users";

    private static final String USER_ID = "id";
    private static final String USER_NAME = "name";
    private static final String USER_EMAIL = "email";
    private static final String USER_USERNAME = "username";
    private static final String USER_PASSWORD = "password";
    private static final String USER_PHONE = "phone";
    private static final String USER_BIRTH_DATE = "birth_date";
    private static final String USER_ADDRESS = "address";
    private static final String USER_IMAGE_URI = "image_uri";

    // Devices table
    private static final String TABLE_DEVICES = "devices";

    private static final String DEVICE_ID = "id";
    private static final String DEVICE_USER_ID = "user_id";
    private static final String DEVICE_NAME = "name";
    private static final String DEVICE_CATEGORY = "category";
    private static final String DEVICE_BRAND = "brand";
    private static final String DEVICE_MODEL = "model";
    private static final String DEVICE_SERIAL_NUMBER = "serial_number";
    private static final String DEVICE_PURCHASE_DATE = "purchase_date";
    private static final String DEVICE_WARRANTY_DATE = "warranty_date";
    private static final String DEVICE_STATUS = "status";
    private static final String DEVICE_SERVICE_CENTER = "service_center";
    private static final String DEVICE_SERVICE_PHONE = "service_phone";
    private static final String DEVICE_SERVICE_EMAIL = "service_email";
    private static final String DEVICE_NOTES = "notes";
    private static final String DEVICE_IMAGE_URI = "image_uri";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(),DATABASE_NAME, null, DATABASE_VERSION);}

    @Override
    public void onConfigure(SQLiteDatabase db) {super.onConfigure(db);db.setForeignKeyConstraintsEnabled(true);}

    @Override
    public void onCreate(SQLiteDatabase db) { String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USER_NAME + " TEXT NOT NULL, " +
                        USER_EMAIL + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                        USER_USERNAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                        USER_PASSWORD + " TEXT NOT NULL, " +
                        USER_PHONE + " TEXT DEFAULT '', " +
                        USER_BIRTH_DATE + " TEXT DEFAULT '', " +
                        USER_ADDRESS + " TEXT DEFAULT '', " +
                        USER_IMAGE_URI + " TEXT DEFAULT ''" + ")";

        String createDevicesTable = "CREATE TABLE " + TABLE_DEVICES + " (" +
                        DEVICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DEVICE_USER_ID + " INTEGER NOT NULL, " +
                        DEVICE_NAME + " TEXT NOT NULL, " +
                        DEVICE_CATEGORY + " TEXT NOT NULL, " +
                        DEVICE_BRAND + " TEXT DEFAULT '', " +
                        DEVICE_MODEL + " TEXT DEFAULT '', " +
                        DEVICE_SERIAL_NUMBER + " TEXT DEFAULT '', " +
                        DEVICE_PURCHASE_DATE + " TEXT DEFAULT '', " +
                        DEVICE_WARRANTY_DATE + " TEXT DEFAULT '', " +
                        DEVICE_STATUS + " TEXT DEFAULT 'Working Well', " +
                        DEVICE_SERVICE_CENTER + " TEXT DEFAULT '', " +
                        DEVICE_SERVICE_PHONE + " TEXT DEFAULT '', " +
                        DEVICE_SERVICE_EMAIL + " TEXT DEFAULT '', " +
                        DEVICE_NOTES + " TEXT DEFAULT '', " +
                        DEVICE_IMAGE_URI + " TEXT DEFAULT '', " +
                        "FOREIGN KEY (" + DEVICE_USER_ID + ") REFERENCES " +
                        TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE" +
                        ")";
        db.execSQL(createUsersTable);
        db.execSQL(createDevicesTable);}
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion
    ) {db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEVICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);}


    public boolean addUser(User user) {
        if (user == null) {return false;}
        if (isUsernameExists(user.getUsername()) || isEmailExists(user.getEmail())) {return false;}
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(USER_NAME, safe(user.getName()));
        values.put(USER_EMAIL, safe(user.getEmail()));
        values.put(USER_USERNAME, safe(user.getUsername()));
        values.put(USER_PASSWORD, safe(user.getPassword()));
        values.put(USER_PHONE, safe(user.getPhone()));
        values.put(USER_BIRTH_DATE, safe(user.getBirthDate()));
        values.put(USER_ADDRESS, safe(user.getAddress()));
        values.put(USER_IMAGE_URI, safe(user.getImageUri()));

        try {long result = db.insertOrThrow(
                    TABLE_USERS, null, values);
            return result != -1;
        } catch (SQLiteConstraintException exception) {
            return false;}}

    public boolean isUsernameExists(String username) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + USER_ID +
                        " FROM " + TABLE_USERS +
                        " WHERE " + USER_USERNAME +
                        " = ? COLLATE NOCASE LIMIT 1",
                new String[]{safe(username)}
        );
        boolean exists = cursor.moveToFirst(); cursor.close();
        return exists;}

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + USER_ID +
                        " FROM " + TABLE_USERS +
                        " WHERE " + USER_EMAIL +
                        " = ? COLLATE NOCASE LIMIT 1",
                new String[]{safe(email)});

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public boolean isUsernameExistsForOtherUser(
            String username,
            int currentUserId
    ) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + USER_ID +
                        " FROM " + TABLE_USERS +
                        " WHERE " + USER_USERNAME +
                        " = ? COLLATE NOCASE" +
                        " AND " + USER_ID + " != ? LIMIT 1",
                new String[]{
                        safe(username),
                        String.valueOf(currentUserId)
                }
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public boolean isEmailExistsForOtherUser(
            String email,
            int currentUserId
    ) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + USER_ID +
                        " FROM " + TABLE_USERS +
                        " WHERE " + USER_EMAIL +
                        " = ? COLLATE NOCASE" +
                        " AND " + USER_ID + " != ? LIMIT 1",
                new String[]{
                        safe(email),
                        String.valueOf(currentUserId)
                }
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public User login(
            String usernameOrEmail,
            String password
    ) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE (" +
                        USER_USERNAME + " = ? COLLATE NOCASE OR " +
                        USER_EMAIL + " = ? COLLATE NOCASE)" +
                        " AND " + USER_PASSWORD + " = ? LIMIT 1",
                new String[]{
                        safe(usernameOrEmail),
                        safe(usernameOrEmail),
                        password == null ? "" : password
                }
        );

        User user = null;

        if (cursor.moveToFirst()) {
            user = getUserFromCursor(cursor);
        }

        cursor.close();

        return user;
    }

    public User getUserById(int userId) {

        if (userId <= 0) {
            return null;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + USER_ID + " = ? LIMIT 1",
                new String[]{String.valueOf(userId)}
        );

        User user = null;

        if (cursor.moveToFirst()) {
            user = getUserFromCursor(cursor);
        }

        cursor.close();

        return user;
    }

    public User findUserByUsernameOrEmail(String usernameOrEmail) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + USER_USERNAME +
                        " = ? COLLATE NOCASE OR " +
                        USER_EMAIL +
                        " = ? COLLATE NOCASE LIMIT 1",
                new String[]{
                        safe(usernameOrEmail),
                        safe(usernameOrEmail)
                }
        );

        User user = null;

        if (cursor.moveToFirst()) {
            user = getUserFromCursor(cursor);
        }

        cursor.close();

        return user;
    }

    public boolean updateUser(User user) {

        if (user == null || user.getId() <= 0) {
            return false;
        }

        if (isUsernameExistsForOtherUser(
                user.getUsername(),
                user.getId()
        )) {
            return false;
        }

        if (isEmailExistsForOtherUser(
                user.getEmail(),
                user.getId()
        )) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(USER_NAME, safe(user.getName()));
        values.put(USER_EMAIL, safe(user.getEmail()));
        values.put(USER_USERNAME, safe(user.getUsername()));
        values.put(USER_PHONE, safe(user.getPhone()));
        values.put(USER_BIRTH_DATE, safe(user.getBirthDate()));
        values.put(USER_ADDRESS, safe(user.getAddress()));
        values.put(USER_IMAGE_URI, safe(user.getImageUri()));

        try {
            int result = db.update(
                    TABLE_USERS,
                    values,
                    USER_ID + " = ?",
                    new String[]{
                            String.valueOf(user.getId())
                    }
            );

            return result > 0;

        } catch (SQLiteConstraintException exception) {
            return false;
        }
    }

    public boolean updatePassword(
            int userId,
            String newPassword
    ) {
        if (userId <= 0
                || newPassword == null
                || newPassword.length() < 6) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(USER_PASSWORD, newPassword);

        int result = db.update(
                TABLE_USERS,
                values,
                USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        return result > 0;
    }



    public boolean addDevice(Device device) {

        if (device == null || device.getUserId() <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = getDeviceValues(device);

        try {
            long result = db.insertOrThrow(
                    TABLE_DEVICES,
                    null,
                    values
            );

            return result != -1;

        } catch (SQLiteConstraintException exception) {
            return false;
        }
    }

    public ArrayList<Device> getAllDevices(int userId) {

        ArrayList<Device> deviceList = new ArrayList<>();

        if (userId <= 0) {
            return deviceList;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_DEVICES +
                        " WHERE " + DEVICE_USER_ID + " = ?" +
                        " ORDER BY " + DEVICE_ID + " DESC",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {
            do {
                deviceList.add(getDeviceFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return deviceList;
    }

    public ArrayList<Device> getDevicesByCategory(
            int userId,
            String category
    ) {
        ArrayList<Device> deviceList = new ArrayList<>();

        if (userId <= 0) {
            return deviceList;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_DEVICES +
                        " WHERE " + DEVICE_USER_ID + " = ?" +
                        " AND " + DEVICE_CATEGORY + " = ?" +
                        " ORDER BY " + DEVICE_ID + " DESC",
                new String[]{
                        String.valueOf(userId),
                        safe(category)
                }
        );

        if (cursor.moveToFirst()) {
            do {
                deviceList.add(getDeviceFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return deviceList;
    }

    public Device getDeviceById(int deviceId) {

        if (deviceId <= 0) {
            return null;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_DEVICES +
                        " WHERE " + DEVICE_ID + " = ? LIMIT 1",
                new String[]{String.valueOf(deviceId)}
        );

        Device device = null;

        if (cursor.moveToFirst()) {
            device = getDeviceFromCursor(cursor);
        }

        cursor.close();

        return device;
    }

    public boolean updateDevice(Device device) {

        if (device == null
                || device.getId() <= 0
                || device.getUserId() <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = getDeviceValues(device);

        int result = db.update(
                TABLE_DEVICES,
                values,
                DEVICE_ID + " = ? AND " +
                        DEVICE_USER_ID + " = ?",
                new String[]{
                        String.valueOf(device.getId()),
                        String.valueOf(device.getUserId())
                }
        );

        return result > 0;
    }

    public boolean deleteDevice(int deviceId) {

        if (deviceId <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                TABLE_DEVICES,
                DEVICE_ID + " = ?",
                new String[]{String.valueOf(deviceId)}
        );

        return result > 0;
    }

    public int getDevicesCount(int userId) {

        if (userId <= 0) {
            return 0;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_DEVICES +
                        " WHERE " + DEVICE_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public int getDevicesCountByStatus(
            int userId,
            String status
    ) {
        if (userId <= 0) {
            return 0;
        }

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_DEVICES +
                        " WHERE " + DEVICE_USER_ID + " = ?" +
                        " AND " + DEVICE_STATUS + " = ?",
                new String[]{
                        String.valueOf(userId),
                        safe(status)
                }
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public int getDevicesUnderWarrantyCount(int userId) {

        ArrayList<Device> devices = getAllDevices(userId);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "d/M/yyyy",
                        Locale.US
                );

        dateFormat.setLenient(false);

        Calendar todayCalendar = Calendar.getInstance();
        todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todayCalendar.set(Calendar.MINUTE, 0);
        todayCalendar.set(Calendar.SECOND, 0);
        todayCalendar.set(Calendar.MILLISECOND, 0);

        Date today = todayCalendar.getTime();
        int count = 0;

        for (Device device : devices) {
            try {
                Date warrantyDate =
                        dateFormat.parse(
                                device.getWarrantyDate()
                        );

                if (warrantyDate != null
                        && !warrantyDate.before(today)) {
                    count++;
                }

            } catch (Exception ignored) {
            }
        }

        return count;
    }

    private ContentValues getDeviceValues(Device device) {

        ContentValues values = new ContentValues();

        values.put(DEVICE_USER_ID, device.getUserId());
        values.put(DEVICE_NAME, safe(device.getName()));
        values.put(DEVICE_CATEGORY, safe(device.getCategory()));
        values.put(DEVICE_BRAND, safe(device.getBrand()));
        values.put(DEVICE_MODEL, safe(device.getModel()));
        values.put(
                DEVICE_SERIAL_NUMBER,
                safe(device.getSerialNumber())
        );
        values.put(
                DEVICE_PURCHASE_DATE,
                safe(device.getPurchaseDate())
        );
        values.put(
                DEVICE_WARRANTY_DATE,
                safe(device.getWarrantyDate())
        );

        String status = safe(device.getStatus());

        if (status.isEmpty()) {
            status = "Working Well";
        }

        values.put(DEVICE_STATUS, status);
        values.put(
                DEVICE_SERVICE_CENTER,
                safe(device.getServiceCenter())
        );
        values.put(
                DEVICE_SERVICE_PHONE,
                safe(device.getServicePhone())
        );
        values.put(
                DEVICE_SERVICE_EMAIL,
                safe(device.getServiceEmail())
        );
        values.put(DEVICE_NOTES, safe(device.getNotes()));
        values.put(
                DEVICE_IMAGE_URI,
                safe(device.getImageUri())
        );

        return values;
    }


    private User getUserFromCursor(Cursor cursor) {

        User user = new User();

        user.setId(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow(USER_ID)
                )
        );

        user.setName(getString(cursor, USER_NAME));
        user.setEmail(getString(cursor, USER_EMAIL));
        user.setUsername(getString(cursor, USER_USERNAME));
        user.setPassword(getString(cursor, USER_PASSWORD));
        user.setPhone(getString(cursor, USER_PHONE));
        user.setBirthDate(getString(cursor, USER_BIRTH_DATE));
        user.setAddress(getString(cursor, USER_ADDRESS));
        user.setImageUri(getString(cursor, USER_IMAGE_URI));

        return user;
    }

    private Device getDeviceFromCursor(Cursor cursor) {

        Device device = new Device();

        device.setId(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow(DEVICE_ID)
                )
        );

        device.setUserId(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DEVICE_USER_ID
                        )
                )
        );

        device.setName(getString(cursor, DEVICE_NAME));
        device.setCategory(getString(cursor, DEVICE_CATEGORY));
        device.setBrand(getString(cursor, DEVICE_BRAND));
        device.setModel(getString(cursor, DEVICE_MODEL));

        device.setSerialNumber(
                getString(
                        cursor,
                        DEVICE_SERIAL_NUMBER
                )
        );

        device.setPurchaseDate(
                getString(
                        cursor,
                        DEVICE_PURCHASE_DATE
                )
        );

        device.setWarrantyDate(
                getString(
                        cursor,
                        DEVICE_WARRANTY_DATE
                )
        );

        device.setStatus(getString(cursor, DEVICE_STATUS));

        device.setServiceCenter(
                getString(
                        cursor,
                        DEVICE_SERVICE_CENTER
                )
        );

        device.setServicePhone(
                getString(
                        cursor,
                        DEVICE_SERVICE_PHONE
                )
        );

        device.setServiceEmail(
                getString(
                        cursor,
                        DEVICE_SERVICE_EMAIL
                )
        );

        device.setNotes(getString(cursor, DEVICE_NOTES));

        device.setImageUri(
                getString(
                        cursor,
                        DEVICE_IMAGE_URI
                )
        );

        return device;
    }

    private String getString(
            Cursor cursor,
            String column
    ) {
        int index = cursor.getColumnIndexOrThrow(column);

        if (cursor.isNull(index)) {
            return "";
        }

        return cursor.getString(index);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}