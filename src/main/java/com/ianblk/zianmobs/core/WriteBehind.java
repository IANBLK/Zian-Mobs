package com.ianblk.zianmobs.core;
import java.util.function.Consumer;

/** Marks state dirty and writes it in batches. A failed write keeps it dirty so the next attempt retries; it never disables the owner. */
public final class WriteBehind {
 public interface Sink{void write()throws Exception;}
 private final Sink sink;private final Consumer<Exception> onFailure;private final Runnable onSuccess;private boolean dirty;
 public WriteBehind(Sink sink,Consumer<Exception> onFailure,Runnable onSuccess){this.sink=sink;this.onFailure=onFailure;this.onSuccess=onSuccess;}
 public void mark(){dirty=true;}
 public boolean dirty(){return dirty;}
 /** Writes now; true when it reached the disk. */
 public boolean flush(){try{sink.write();dirty=false;onSuccess.run();return true;}catch(Exception error){dirty=true;onFailure.accept(error);return false;}}
 /** Writes only when something changed; true when nothing is left unsaved. */
 public boolean flushIfDirty(){return !dirty||flush();}
}
