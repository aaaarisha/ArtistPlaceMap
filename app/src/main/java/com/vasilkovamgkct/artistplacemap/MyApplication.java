package com.vasilkovamgkct.artistplacemap;

import android.app.Application;
import com.yandex.mapkit.MapKitFactory;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Устанавливаем ключ API до инициализации MapKit
        MapKitFactory.setApiKey("32bcb478-62f4-4b29-9610-03a04627a515");
        MapKitFactory.initialize(this);
    }
}

