# Binder 回调类由车机进程按描述符调用，保持类名。
-keep class com.jidu.carsdk.cap.CapAsyncBinder { *; }
-keep class com.jidu.carsdk.map.GuidanceBinder { *; }
-keep class com.jidu.carsdk.map.PositionBinder { *; }
-keep class com.jidu.carsdk.map.MapAbilityBinder { *; }
-keep class com.jidu.carsdk.map.MapStatusBinder { *; }
-keep class com.jidu.carsdk.map.RouteStatusBinder { *; }
-keep class com.jidu.carsdk.map.EngineStatusBinder { *; }
