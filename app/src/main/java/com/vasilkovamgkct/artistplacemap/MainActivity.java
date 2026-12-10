package com.vasilkovamgkct.artistplacemap;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        LinearLayout animatedTextContainer = findViewById(R.id.animatedTextContainer);
        String text = getString(R.string.artistplacemap);

        // Запуск анимации текста
        startTextAnimation(animatedTextContainer);

        // Переход к фрагменту после анимации с задержкой
        new Handler().postDelayed(this::showAuthFragment, 5000); // Задержка 5 секунд (для завершения анимации)

    }



    // Анимация текста с увеличением, затем плавное затухание
    private void startTextAnimation(LinearLayout container) {
        TextView animatedTextView = findViewById(R.id.animatedTextView);

        // Анимация увеличения текста
        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(animatedTextView, "scaleX", 1f, 1.5f, 1f);
        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(animatedTextView, "scaleY", 1f, 1.5f, 1f);
        scaleXAnimator.setDuration(1000);
        scaleYAnimator.setDuration(1000);

        // Анимация затухания текста
        AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
        fadeOut.setDuration(2000);  // Затухание в течение 2 секунд
        fadeOut.setStartOffset(1000); // Начало затухания через 1 секунду после увеличения
        fadeOut.setFillAfter(true); // Сохранение состояния прозрачности после анимации

        // Настройка последовательного запуска анимаций
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleXAnimator, scaleYAnimator);
        animatorSet.start();

        // Запуск затухания после завершения анимации увеличения
        animatedTextView.startAnimation(fadeOut);

        // Исчезновение текста и плавное появление фрагмента
        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
                // Ничего не нужно делать при старте
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                // Скрываем текст после затухания
                animatedTextView.setVisibility(View.GONE);
                showAuthFragment();  // Появление фрагмента
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
                // Ничего не нужно делать при повторении
            }
        });
    }

    // Переход к фрагменту регистрации
    private void showAuthFragment() {
        if (!isFinishing()) {  // Проверяем, что активность не завершается
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.fragment_container, new AuthFragment());
            fragmentTransaction.commitAllowingStateLoss(); // Используем commitAllowingStateLoss для предотвращения ошибок
        }
    }

}
