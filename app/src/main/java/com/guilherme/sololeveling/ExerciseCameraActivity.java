package com.guilherme.sololeveling;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Size;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.util.TypedValue;
import androidx.annotation.NonNull;
import androidx.activity.ComponentActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseDetection;
import com.google.mlkit.vision.pose.PoseDetector;
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions;
import com.google.mlkit.vision.pose.PoseLandmark;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExerciseCameraActivity extends ComponentActivity {
    private static final int CAMERA_PERMISSION = 901;
    private PreviewView previewView;
    private TextView countText, instructionText;
    private Button finishButton;
    private PoseDetector detector;
    private ExecutorService cameraExecutor;
    private String exerciseType = "pushup";
    private int repetitions = 0;
    private int goal = 100;
    private boolean reachedDown = false;
    private boolean processing = false;
    private long lastCountAt = 0;
    private int downFrames = 0;
    private int upFrames = 0;
    private double smoothedAngle = -1;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        exerciseType = getIntent().getStringExtra("exercise_type");
        if (exerciseType == null) exerciseType = "pushup";
        goal = getIntent().getIntExtra("exercise_goal", 100);
        cameraExecutor = Executors.newSingleThreadExecutor();
        PoseDetectorOptions options = new PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE).build();
        detector = PoseDetection.getClient(options);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(20),dp(16),dp(16));
        root.setBackgroundColor(Color.rgb(5,8,20));
        TextView title = new TextView(this);
        title.setText(exerciseType.equals("pushup") ? "SENSOR DE FLEXÕES" : "SENSOR DE ABDOMINAIS");
        title.setTextColor(Color.WHITE); title.setTextSize(22); title.setGravity(Gravity.CENTER);
        root.addView(title,new LinearLayout.LayoutParams(-1,dp(48)));
        countText = new TextView(this);
        countText.setText("0 / "+goal); countText.setTextColor(Color.rgb(112,174,255));
        countText.setTextSize(30); countText.setGravity(Gravity.CENTER);
        root.addView(countText,new LinearLayout.LayoutParams(-1,dp(54)));
        instructionText = new TextView(this);
        instructionText.setText("Posicione o corpo inteiro de lado para a câmera. Deixe o celular firme.");
        instructionText.setTextColor(Color.LTGRAY); instructionText.setTextSize(14);
        instructionText.setGravity(Gravity.CENTER);
        root.addView(instructionText,new LinearLayout.LayoutParams(-1,dp(56)));
        previewView = new PreviewView(this);
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(-1,0,1);
        previewParams.topMargin=dp(8); previewParams.bottomMargin=dp(12);
        root.addView(previewView,previewParams);
        finishButton = new Button(this);
        finishButton.setText("FINALIZAR E SALVAR");
        finishButton.setOnClickListener(v -> finishWithResult());
        root.addView(finishButton,new LinearLayout.LayoutParams(-1,dp(52)));
        setContentView(root);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCamera();
        else ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},CAMERA_PERMISSION);
    }

    private int dp(float value) { return (int)(value*getResources().getDisplayMetrics().density+0.5f); }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future=ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider=future.get();
                Preview preview=new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                ImageAnalysis analysis=new ImageAnalysis.Builder()
                    .setTargetResolution(new Size(480,360))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();
                analysis.setAnalyzer(cameraExecutor,imageProxy -> {
                    if(processing || imageProxy.getImage()==null) { imageProxy.close(); return; }
                    processing=true;
                    InputImage image=InputImage.fromMediaImage(imageProxy.getImage(),imageProxy.getImageInfo().getRotationDegrees());
                    detector.process(image)
                        .addOnSuccessListener(this::analyzePose)
                        .addOnFailureListener(e -> runOnUiThread(() -> instructionText.setText("Não consegui identificar a pose. Ajuste a posição e tente novamente.")))
                        .addOnCompleteListener(task -> { processing=false; imageProxy.close(); });
                });
                provider.unbindAll();
                provider.bindToLifecycle(this,CameraSelector.DEFAULT_FRONT_CAMERA,preview,analysis);
            } catch(Exception e) {
                instructionText.setText("Não foi possível iniciar a câmera. Verifique a permissão.");
            }
        },ContextCompat.getMainExecutor(this));
    }

    private void analyzePose(Pose pose) {
        PoseLandmark shoulder=pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER);
        PoseLandmark hip=pose.getPoseLandmark(PoseLandmark.LEFT_HIP);
        PoseLandmark knee=pose.getPoseLandmark(PoseLandmark.LEFT_KNEE);
        PoseLandmark elbow=pose.getPoseLandmark(PoseLandmark.LEFT_ELBOW);
        PoseLandmark wrist=pose.getPoseLandmark(PoseLandmark.LEFT_WRIST);
        if(shoulder==null||hip==null||knee==null) {
            shoulder=pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER);
            hip=pose.getPoseLandmark(PoseLandmark.RIGHT_HIP);
            knee=pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE);
            elbow=pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW);
            wrist=pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST);
        }
        if(shoulder==null||hip==null||knee==null) {
            runOnUiThread(() -> instructionText.setText("Corpo não detectado. Afaste um pouco o celular e fique de lado."));
            return;
        }
        // Ignore landmarks with low confidence to prevent random pose jumps.
        if (shoulder.getInFrameLikelihood()<0.70f || hip.getInFrameLikelihood()<0.70f ||
            knee.getInFrameLikelihood()<0.70f) return;
        double angle;
        if(exerciseType.equals("pushup")) {
            if(elbow==null||wrist==null || elbow.getInFrameLikelihood()<0.70f ||
                wrist.getInFrameLikelihood()<0.70f) return;
            angle=angle(shoulder,elbow,wrist);
            updateRep(angle,85,160);
        } else {
            angle=angle(shoulder,hip,knee);
            updateRep(angle,155,95);
        }
    }

    private double angle(PoseLandmark a,PoseLandmark b,PoseLandmark c) {
        double abx=a.getPosition().x-b.getPosition().x, aby=a.getPosition().y-b.getPosition().y;
        double cbx=c.getPosition().x-b.getPosition().x, cby=c.getPosition().y-b.getPosition().y;
        double dot=abx*cbx+aby*cby;
        double mag=Math.sqrt((abx*abx+aby*aby)*(cbx*cbx+cby*cby));
        if(mag==0) return 180;
        return Math.toDegrees(Math.acos(Math.max(-1,Math.min(1,dot/mag))));
    }

    private void updateRep(double angle,double bentThreshold,double straightThreshold) {
        long now=System.currentTimeMillis();
        // Smooth frame-to-frame pose jitter and require a stable position over several frames.
        if (smoothedAngle < 0) smoothedAngle = angle;
        smoothedAngle = smoothedAngle * 0.72 + angle * 0.28;
        if (now-lastCountAt<1200) return;

        boolean bent = exerciseType.equals("pushup")
            ? smoothedAngle < bentThreshold
            : smoothedAngle > bentThreshold;
        boolean straight = exerciseType.equals("pushup")
            ? smoothedAngle > straightThreshold
            : smoothedAngle < straightThreshold;

        if (bent) {
            downFrames++;
            upFrames=0;
            if (downFrames>=4) reachedDown=true;
        } else if (straight) {
            upFrames++;
            downFrames=0;
            if (upFrames>=4 && reachedDown) {
                repetitions++;
                reachedDown=false;
                lastCountAt=now;
                upFrames=0;
            }
        } else {
            downFrames=0;
            upFrames=0;
        }

        runOnUiThread(() -> {
            countText.setText(repetitions+" / "+goal);
            instructionText.setText(reachedDown
                ? "Posição reconhecida. Volte devagar à posição inicial."
                : "Aguardando uma repetição completa. Mantenha o corpo visível.");
            if(repetitions>=goal) instructionText.setText("META ATINGIDA! Você pode finalizar.");
        });
    }

    private void finishWithResult() {
        getIntent().putExtra("repetitions",repetitions);
        setResult(RESULT_OK,getIntent());
        finish();
    }

    @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==CAMERA_PERMISSION && grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED) startCamera();
        else { setResult(RESULT_CANCELED); finish(); }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if(detector!=null) detector.close();
        if(cameraExecutor!=null) cameraExecutor.shutdown();
    }
}
