package com.agentlab.stickerkeyboard.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class StickerDatabase_Impl extends StickerDatabase {
  private volatile StickerPackDao _stickerPackDao;

  private volatile StickerDao _stickerDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `sticker_packs` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `stickers` (`id` TEXT NOT NULL, `packId` TEXT NOT NULL, `filename` TEXT NOT NULL, `filePath` TEXT NOT NULL, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`packId`) REFERENCES `sticker_packs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stickers_packId` ON `stickers` (`packId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ad275c4f23940e2000937272ea6dbea6')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `sticker_packs`");
        db.execSQL("DROP TABLE IF EXISTS `stickers`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsStickerPacks = new HashMap<String, TableInfo.Column>(4);
        _columnsStickerPacks.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickerPacks.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickerPacks.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickerPacks.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStickerPacks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStickerPacks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoStickerPacks = new TableInfo("sticker_packs", _columnsStickerPacks, _foreignKeysStickerPacks, _indicesStickerPacks);
        final TableInfo _existingStickerPacks = TableInfo.read(db, "sticker_packs");
        if (!_infoStickerPacks.equals(_existingStickerPacks)) {
          return new RoomOpenHelper.ValidationResult(false, "sticker_packs(com.agentlab.stickerkeyboard.data.model.StickerPack).\n"
                  + " Expected:\n" + _infoStickerPacks + "\n"
                  + " Found:\n" + _existingStickerPacks);
        }
        final HashMap<String, TableInfo.Column> _columnsStickers = new HashMap<String, TableInfo.Column>(5);
        _columnsStickers.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickers.put("packId", new TableInfo.Column("packId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickers.put("filename", new TableInfo.Column("filename", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickers.put("filePath", new TableInfo.Column("filePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStickers.put("addedAt", new TableInfo.Column("addedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStickers = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysStickers.add(new TableInfo.ForeignKey("sticker_packs", "CASCADE", "NO ACTION", Arrays.asList("packId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesStickers = new HashSet<TableInfo.Index>(1);
        _indicesStickers.add(new TableInfo.Index("index_stickers_packId", false, Arrays.asList("packId"), Arrays.asList("ASC")));
        final TableInfo _infoStickers = new TableInfo("stickers", _columnsStickers, _foreignKeysStickers, _indicesStickers);
        final TableInfo _existingStickers = TableInfo.read(db, "stickers");
        if (!_infoStickers.equals(_existingStickers)) {
          return new RoomOpenHelper.ValidationResult(false, "stickers(com.agentlab.stickerkeyboard.data.model.Sticker).\n"
                  + " Expected:\n" + _infoStickers + "\n"
                  + " Found:\n" + _existingStickers);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "ad275c4f23940e2000937272ea6dbea6", "a7890ea776933ccad983cfb8f4cc833c");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "sticker_packs","stickers");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `sticker_packs`");
      _db.execSQL("DELETE FROM `stickers`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(StickerPackDao.class, StickerPackDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(StickerDao.class, StickerDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public StickerPackDao stickerPackDao() {
    if (_stickerPackDao != null) {
      return _stickerPackDao;
    } else {
      synchronized(this) {
        if(_stickerPackDao == null) {
          _stickerPackDao = new StickerPackDao_Impl(this);
        }
        return _stickerPackDao;
      }
    }
  }

  @Override
  public StickerDao stickerDao() {
    if (_stickerDao != null) {
      return _stickerDao;
    } else {
      synchronized(this) {
        if(_stickerDao == null) {
          _stickerDao = new StickerDao_Impl(this);
        }
        return _stickerDao;
      }
    }
  }
}
