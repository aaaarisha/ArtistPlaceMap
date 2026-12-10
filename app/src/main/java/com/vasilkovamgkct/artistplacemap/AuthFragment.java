package com.vasilkovamgkct.artistplacemap;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

public class AuthFragment extends Fragment {

    private EditText loginUsername, loginPassword, adminCode; // Поле для кода администратора
    private ImageButton showPassword;
    private Button buttonLogin;
    private TextView signupRedirectText;
    private boolean isPasswordVisible = false;
    private final String YOUR_ADMIN_CODE = "admin123";
    private PreferenceManager preferenceManager;

    public AuthFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auth, container, false);

        // Инициализация UI-элементов
        loginUsername = view.findViewById(R.id.login_username);
        loginPassword = view.findViewById(R.id.login_password);
        adminCode = view.findViewById(R.id.adminCode); // Инициализация поля для кода администратора
        showPassword = view.findViewById(R.id.show_password);
        buttonLogin = view.findViewById(R.id.buttonLogin);
        signupRedirectText = view.findViewById(R.id.signupRedirectText);
        // Инициализация PreferenceManager
        preferenceManager = new PreferenceManager(getActivity());

        // Установка слушателей
        setListeners();

        return view;
    }



    private void setListeners() {
        // Обработка показа и скрытия пароля
        showPassword.setOnClickListener(v -> togglePasswordVisibility());

        // Обработка нажатия на кнопку входа
        buttonLogin.setOnClickListener(v -> {
            if (isValidSignInDetails()) {
                signIn();
            }
        });

        // Переход к регистрации
        signupRedirectText.setOnClickListener(v -> {
            FragmentManager fragmentManager = getParentFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, new SignupFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            loginPassword.setTransformationMethod(new PasswordTransformationMethod());
            showPassword.setImageResource(R.drawable.show);
        } else {
            loginPassword.setTransformationMethod(null);
            showPassword.setImageResource(R.drawable.hide);
        }
        loginPassword.setSelection(loginPassword.length());
        isPasswordVisible = !isPasswordVisible;
    }

    private void signIn() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Проверка на пустые поля
        if (!isValidSignInDetails()) {
            return;
        }

        // Выполнение запроса к Firestore
        db.collection(Constanst.KEY_COLLECTION_USERS) // Используем коллекцию из констант
                .whereEqualTo(Constanst.KEY_NAME, loginUsername.getText().toString())
                .whereEqualTo(Constanst.KEY_PASSWORD, loginPassword.getText().toString())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().getDocuments().size() > 0) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);
                        String userId = documentSnapshot.getId(); // Получение userId


                        preferenceManager.putString(Constanst.KEY_USER_ID, userId);

                        // Проверка роли пользователя
                        if (adminCode.getText().toString().equals(YOUR_ADMIN_CODE) &&
                                Constanst.KEY_ADMIN_ROLE.equals(documentSnapshot.getString(Constanst.KEY_ROLE))) {
                            showToast("Вы вошли как Администратор!");
                            Intent intent = new Intent(getActivity(), AdminActivity.class); // Переход к активности администратора

                            startActivity(intent);
                        } else {
                            showToast("Вы вошли как Пользователь!");
                            Intent intent = new Intent(getActivity(), MainActivity2.class);
                            intent.putExtra(Constanst.KEY_USER_ID, userId); // Передаем userId в следующую активность
                            startActivity(intent);
                        }
                    } else {
                        if (task.getException() != null) {
                            showToast("Ошибка: " + task.getException().getMessage());
                        } else {
                            showToast("Не удалось найти пользователя");
                        }
                    }
                });
    }

    private void showToast(String message) {
        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
    }

    private boolean isValidSignInDetails() {
        if (loginUsername.getText().toString().trim().isEmpty()) {
            showToast("Введите имя пользователя");
            return false;
        } else if (loginPassword.getText().toString().trim().isEmpty()) {
            showToast("Введите пароль");
            return false;
        }
        return true;
    }
}
