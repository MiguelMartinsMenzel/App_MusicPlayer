package android.miguel;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageButton btnPlay, btnPause, btnStop;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlay = findViewById(R.id.btnPlay);
        btnPause = findViewById(R.id.btnPause);
        btnStop = findViewById(R.id.btnStop);

        // cria o mediaPlayer (mas sem iniciar automaticamente)
        createMediaPlayerIfNeeded();

        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)  {
                // se foi parado anteriormente, recria o mediaPlayer
                createMediaPlayerIfNeeded();

                if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                }
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)  {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)  {
                if (mediaPlayer != null) {
                    // stop + release -> depois de stop precisa recriar para tocar de novo
                    try {
                        if (mediaPlayer.isPlaying()) {
                            mediaPlayer.stop();
                        }
                    } catch (IllegalStateException ignored) { }
                    mediaPlayer.release();
                    mediaPlayer = null;
                }
            }
        });
    }

    private void createMediaPlayerIfNeeded() {
        if (mediaPlayer == null) {
            // R.raw.nothing é o arquivo que você deve colocar em res/raw/nothing.mp3
            mediaPlayer = MediaPlayer.create(this, R.raw.dameumgrr);
            // quando terminar a música, podemos liberar o mediaPlayer (opcional)
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    // libera recursos ao terminar
                    try {
                        mp.stop(); // normalmente já está no estado PlaybackCompleted, mas por segurança
                    } catch (IllegalStateException ignored) { }
                    mp.release();
                    mediaPlayer = null;
                }
            });
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Se quiser que a música comece automaticamente ao abrir, descomente:
        // createMediaPlayerIfNeeded();
        // if (mediaPlayer != null) mediaPlayer.start();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // pausa a música quando o app for parcialmente ocultado (boa prática de lifecycle)
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // libera todo recurso quando Activity for destruída
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            } catch (IllegalStateException ignored) { }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
