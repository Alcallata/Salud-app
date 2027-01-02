package io.github.alcallata.midiapasos;

import android.content.*;

public class ArranqueReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) { PasosService.arrancar(context); }
}
