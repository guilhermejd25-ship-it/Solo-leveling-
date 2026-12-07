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
    private String progressKey;
    private boolean reachedDown = false;
    private boolean processing = false;
    private long lastCountAt = 0;
    private int downFrames = 0;
    private int upFrames = 0;
    private double smoothedAngle = -1;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        exerciseType = getIntent().getStringExtra("exercise_type");
        if (exerciseType == null) exerciseType = "pushup";
        goal = getIntent().getIntExtra("exercise_goal", 100);
        java.util.Calendar cycle = java.util.Calendar.getInstance();
        if (cycle.get(java.util.Calendar.HOUR_OF_DAY) < 11) cycle.add(java.util.Calendar.DAY_OF_YEAR, -1);
        String today = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(cycle.getTime());
        progressKey = "camera_reps_" + exerciseType + "_" + today;
        repetitions = getSharedPreferences("hunter_system", MODE_PRIVATE).getInt(progressKey, 0);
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
        countText.setText(repetitions+" / "+goal); countText.setTextColor(Color.rgb(112,174,255));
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
        // Escolhe automaticamente o lado mais visível para evitar falhas quando
        // um braço/perna fica parcialmente escondido na imagem.
        PoseLandmark leftShoulder=pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER);
        PoseLandmark leftHip=pose.getPoseLandmark(PoseLandmark.LEFT_HIP);
        PoseLandmark leftKnee=pose.getPoseLandmark(PoseLandmark.LEFT_KNEE);
        PoseLandmark leftElbow=pose.getPoseLandmark(PoseLandmark.LEFT_ELBOW);
        PoseLandmark leftWrist=pose.getPoseLandmark(PoseLandmark.LEFT_WRIST);

        PoseLandmark rightShoulder=pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER);
        PoseLandmark rightHip=pose.getPoseLandmark(PoseLandmark.RIGHT_HIP);
        PoseLandmark rightKnee=pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE);
        PoseLandmark rightElbow=pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW);
        PoseLandmark rightWrist=pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST);

        PoseLandmark shoulder, hip, knee, elbow, wrist;
        float leftScore, rightScore;
        if (exerciseType.equals("pushup")) {
            leftScore = visibility(leftShoulder) + visibility(leftElbow) + visibility(leftWrist);
            rightScore = visibility(rightShoulder) + visibility(rightElbow) + visibility(rightWrist);
        } else {
            leftScore = visibility(leftShoulder) + visibility(leftHip) + visibility(leftKnee);
            rightScore = visibility(rightShoulder) + visibility(rightHip) + visibility(rightKnee);
        }
        if (leftScore >= rightScore) {
            shoulder=leftShoulder; hip=leftHip; knee=leftKnee;
            elbow=leftElbow; wrist=leftWrist;
        } else {
            shoulder=rightShoulder; hip=rightHip; knee=rightKnee;
            elbow=rightElbow; wrist=rightWrist;
        }

        if (exerciseType.equals("pushup")) {
            if (visibility(shoulder)<0.50f || visibility(elbow)<0.50f || visibility(wrist)<0.50f) {
                resetPoseFrames();
                smoothedAngle=-1;
                runOnUiThread(() -> instructionText.setText(
                    "Mostre ombro, cotovelo e pulso de lado para a câmera."));
                return;
            }
        } else if (visibility(shoulder)<0.50f || visibility(hip)<0.50f || visibility(knee)<0.50f) {
            resetPoseFrames();
            smoothedAngle=-1;
            runOnUiThread(() -> instructionText.setText(
                "Mostre ombro, quadril e joelho. Afaste o celular e fique de lado."));
            return;
        }

        double measuredAngle;
        if (exerciseType.equals("pushup")) {
            if (visibility(elbow)<0.50f || visibility(wrist)<0.50f) {
                resetPoseFrames();
                smoothedAngle=-1;
                runOnUiThread(() -> instructionText.setText(
                    "Mostre também o braço inteiro para a câmera."));
                return;
            }
            measuredAngle=angle(shoulder,elbow,wrist);
            // Cotovelo dobrado = descida; braço estendido = retorno.
            updateRep(measuredAngle,100,150);
        } else {
            // No abdominal, o ângulo do quadril diminui ao subir e aumenta ao deitar.
            measuredAngle=angle(shoulder,hip,knee);
            updateRep(measuredAngle,110,145);
        }
    }

    private float visibility(PoseLandmark landmark) {
        return landmark == null ? 0f : landmark.getInFrameLikelihood();
    }

    private void resetPoseFrames() {
        downFrames=0;
        upFrames=0;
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
        smoothedAngle = smoothedAngle * 0.55 + angle * 0.45;
        if (now-lastCountAt<800) return;

        boolean bent = smoothedAngle < bentThreshold;
        boolean straight = smoothedAngle > straightThreshold;

        if (bent) {
            downFrames++;
            upFrames=0;
            if (downFrames>=3) reachedDown=true;
        } else if (straight) {
            upFrames++;
            downFrames=0;
            if (upFrames>=3 && reachedDown) {
                repetitions++;
                persistRepetitions();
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

    private void persistRepetitions() {
        if (progressKey != null) getSharedPreferences("hunter_system", MODE_PRIVATE).edit().putInt(progressKey, repetitions).apply();
    }

    private void finishWithResult() {
        persistRepetitions();
        getIntent().putExtra("repetitions",repetitions);
        setResult(RESULT_OK,getIntent());
        finish();
    }

    @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==CAMERA_PERMISSION && grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED) startCamera();
        else { setResult(RESULT_CANCELED); finish(); }
    }

    @Override public void onBackPressed() {
        finishWithResult();
    }

    @Override protected void onStop() {
        persistRepetitions();
        super.onStop();
    }

    @Override protected void onDestroy() {
        persistRepetitions();
        super.onDestroy();
        if(detector!=null) detector.close();
        if(cameraExecutor!=null) cameraExecutor.shutdown();
    }
}
