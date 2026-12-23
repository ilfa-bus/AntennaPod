package de.danoeh.antennapod.ui.glide;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.Registry;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory;
import com.bumptech.glide.module.AppGlideModule;

import de.danoeh.antennapod.model.feed.EmbeddedChapterImage;
import java.io.InputStream;

import com.bumptech.glide.request.RequestOptions;
import java.nio.ByteBuffer;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.data.DataFetcher;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.load.model.ModelLoaderFactory;
import com.bumptech.glide.load.model.MultiModelLoaderFactory;
import com.bumptech.glide.signature.ObjectKey;
import java.io.File;
import java.io.InputStream;
import java.nio.ByteBuffer;

/**
 * {@see com.bumptech.glide.integration.okhttp.OkHttpGlideModule}
 */
@GlideModule
public class ApGlideModule extends AppGlideModule {
    private static final long MEGABYTES = 1024 * 1024;

    @Override
    public void applyOptions(@NonNull Context context, @NonNull GlideBuilder builder) {
        builder.setDefaultRequestOptions(new RequestOptions()
                .format(DecodeFormat.PREFER_ARGB_8888)
                .diskCacheStrategy(DiskCacheStrategy.ALL));
        builder.setLogLevel(Log.WARN);
        builder.setDiskCache(new InternalCacheDiskCacheFactory(context, 250 * MEGABYTES));
    }

    @Override
    public void registerComponents(@NonNull Context context, @NonNull Glide glide, @NonNull Registry registry) {registry.replace(String.class, InputStream.class, BlockedModelLoader.factory(InputStream.class));
registry.replace(String.class, ParcelFileDescriptor.class, BlockedModelLoader.factory(ParcelFileDescriptor.class));
registry.replace(String.class, AssetFileDescriptor.class, BlockedModelLoader.factory(AssetFileDescriptor.class));
registry.replace(GlideUrl.class, InputStream.class, BlockedModelLoader.factory(InputStream.class));
registry.replace(Uri.class, InputStream.class, BlockedModelLoader.factory(InputStream.class));
registry.replace(Uri.class, ParcelFileDescriptor.class, BlockedModelLoader.factory(ParcelFileDescriptor.class));
registry.replace(Uri.class, AssetFileDescriptor.class, BlockedModelLoader.factory(AssetFileDescriptor.class));
registry.replace(File.class, InputStream.class, BlockedModelLoader.factory(InputStream.class));
registry.replace(File.class, ByteBuffer.class, BlockedModelLoader.factory(ByteBuffer.class));
registry.replace(File.class, ParcelFileDescriptor.class, BlockedModelLoader.factory(ParcelFileDescriptor.class));    }
private static class BlockedModelLoader<M, D> implements ModelLoader<M, D> {
    private final Class<D> dataClass;

    BlockedModelLoader(Class<D> dataClass) {
        this.dataClass = dataClass;
    }

    @Override
    public LoadData<D> buildLoadData(@NonNull M model, int width, int height, @NonNull Options options) {
        return new LoadData<>(new ObjectKey(model), new DataFetcher<D>() {
            @Override
            public void loadData(@NonNull Priority priority, @NonNull DataCallback<? super D> callback) {
                callback.onLoadFailed(new Exception("Images disabled"));
            }

            @Override
            public void cleanup() { }

            @Override
            public void cancel() { }

            @NonNull
            @Override
            public Class<D> getDataClass() {
                return dataClass;
            }

            @NonNull
            @Override
            public DataSource getDataSource() {
                return DataSource.LOCAL;
            }
        });
    }

    @Override
    public boolean handles(@NonNull M model) {
        return true;
    }

    static <M, D> ModelLoaderFactory<M, D> factory(Class<D> dataClass) {
        return new ModelLoaderFactory<M, D>() {
            @NonNull
            @Override
            public ModelLoader<M, D> build(@NonNull MultiModelLoaderFactory multiFactory) {
                return new BlockedModelLoader<>(dataClass);
            }

            @Override
            public void teardown() { }
        };
    }
}
}
