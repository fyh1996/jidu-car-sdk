package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import com.jidu.carsdk.BinderCalls;

import java.util.concurrent.Callable;

/**
 * MapAPIService 各模块客户端的公共基类。
 *
 * <p>每个模块都是 {@code getAPIBinder(模块名)} 返回的独立 Binder，有自己的 DESCRIPTOR
 * 和事务号表。调用统一走 {@link BinderCalls#await} 加硬超时，与 SDK 其他部分一致：
 * 阻塞调用不要放在主线程。
 */
abstract class MapApiModule {
    static final long DEFAULT_TIMEOUT_MS = 5000L;

    /** 写入请求 Parcel（不含 interface token）。 */
    interface Request {
        void write(Parcel out);
    }

    /** 读取应答 Parcel（已读过 readException）。 */
    interface Reply<T> {
        T read(Parcel in);
    }

    private final IBinder remote;
    private final String descriptor;
    private final String tag;

    MapApiModule(IBinder remote, String descriptor, String tag) {
        if (remote == null) {
            throw new IllegalArgumentException("remote");
        }
        this.remote = remote;
        this.descriptor = descriptor;
        this.tag = tag;
    }

    public final String descriptor() {
        return descriptor;
    }

    final IBinder remote() {
        return remote;
    }

    /** 执行一次同步事务。request 为 null 表示不带参数。 */
    final <T> T call(final int code, final Request request, final Reply<T> reply, String name)
            throws RemoteException {
        return BinderCalls.await(new Callable<T>() {
            @Override
            public T call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(descriptor);
                    if (request != null) {
                        request.write(in);
                    }
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return reply == null ? null : reply.read(out);
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, tag + ":" + name, DEFAULT_TIMEOUT_MS);
    }

    final void callVoid(int code, Request request, String name) throws RemoteException {
        call(code, request, null, name);
    }

    final int callInt(int code, Request request, String name) throws RemoteException {
        return call(code, request, new Reply<Integer>() {
            @Override
            public Integer read(Parcel in) {
                return Integer.valueOf(in.readInt());
            }
        }, name).intValue();
    }

    final boolean callBoolean(int code, Request request, String name) throws RemoteException {
        return call(code, request, new Reply<Boolean>() {
            @Override
            public Boolean read(Parcel in) {
                return Boolean.valueOf(in.readInt() != 0);
            }
        }, name).booleanValue();
    }

    final float callFloat(int code, Request request, String name) throws RemoteException {
        return call(code, request, new Reply<Float>() {
            @Override
            public Float read(Parcel in) {
                return Float.valueOf(in.readFloat());
            }
        }, name).floatValue();
    }

    /** 读 {@code readInt() != 0 ? MSBaseError : null}。 */
    final MapServiceError callError(int code, Request request, String name) throws RemoteException {
        return call(code, request, new Reply<MapServiceError>() {
            @Override
            public MapServiceError read(Parcel in) {
                if (in.readInt() == 0) {
                    return null;
                }
                return new MapServiceError(in.readInt(), in.readString());
            }
        }, name);
    }

    /** 读 {@code readInt() != 0 ? MSResult : null}。 */
    final MapApiResult callResult(int code, Request request, String name) throws RemoteException {
        return call(code, request, new Reply<MapApiResult>() {
            @Override
            public MapApiResult read(Parcel in) {
                return MapApiResult.readNullable(in);
            }
        }, name);
    }

    /** 读 {@code readInt() != 0 ? CREATOR.createFromParcel : null}，body 交给 reader。 */
    final <T> T callNullable(int code, Request request, final MapApiParcel.Reader<T> reader,
                             String name) throws RemoteException {
        return call(code, request, new Reply<T>() {
            @Override
            public T read(Parcel in) {
                return in.readInt() == 0 ? null : reader.read(in);
            }
        }, name);
    }

    /** 读 {@code createTypedArrayList}，元素 body 交给 reader。 */
    final <T> java.util.List<T> callTypedList(int code, Request request,
                                              final MapApiParcel.Reader<T> reader, String name)
            throws RemoteException {
        return call(code, request, new Reply<java.util.List<T>>() {
            @Override
            public java.util.List<T> read(Parcel in) {
                return MapApiParcel.readTypedList(in, reader);
            }
        }, name);
    }

    /** 返回值结构未解码时，把应答剩余字节整体返回。 */
    final byte[] callRaw(int code, Request request, String name) throws RemoteException {
        return call(code, request, new Reply<byte[]>() {
            @Override
            public byte[] read(Parcel in) {
                return MapApiParcel.readRemaining(in);
            }
        }, name);
    }

    // ------------------------------------------------------------ 请求构造器

    static Request binder(final IBinder value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                out.writeStrongBinder(value);
            }
        };
    }

    static Request token(final MapApiToken value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, value);
            }
        };
    }

    static Request tokenAndBinder(final MapApiToken token, final IBinder listener) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeStrongBinder(listener);
            }
        };
    }

    static Request tokenAndInt(final MapApiToken token, final int value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeInt(value);
            }
        };
    }

    static Request tokenAndIntAndBinder(final MapApiToken token, final int value, final IBinder listener) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeInt(value);
                out.writeStrongBinder(listener);
            }
        };
    }

    static Request tokenAndString(final MapApiToken token, final String value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeString(value);
            }
        };
    }

    static Request tokenAndStringAndBinder(final MapApiToken token, final String value,
                                           final IBinder listener) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeString(value);
                out.writeStrongBinder(listener);
            }
        };
    }

    static Request tokenAndStringList(final MapApiToken token, final java.util.List<String> values) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeStringList(values);
            }
        };
    }

    static Request tokenAndByteArray(final MapApiToken token, final byte[] value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                out.writeByteArray(value);
            }
        };
    }

    static Request intValue(final int value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                out.writeInt(value);
            }
        };
    }

    static Request stringValue(final String value) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                out.writeString(value);
            }
        };
    }

    static Request stringAndBinder(final String value, final IBinder listener) {
        return new Request() {
            @Override
            public void write(Parcel out) {
                out.writeString(value);
                out.writeStrongBinder(listener);
            }
        };
    }
}
