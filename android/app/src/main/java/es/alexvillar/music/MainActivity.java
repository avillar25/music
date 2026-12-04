package es.alexvillar.music;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(NasPlugin.class);
        registerPlugin(UpdaterPlugin.class);
        registerPlugin(MediaPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
