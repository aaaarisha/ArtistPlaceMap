package com.vasilkovamgkct.artistplacemap;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.vasilkovamgkct.artistplacemap.databinding.FragmentSignupBinding;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.util.HashMap;

public class SignupFragment extends Fragment {

    private FragmentSignupBinding binding;
    private FirebaseFirestore db;

    private final String YOUR_ADMIN_CODE = "admin123";
    private PreferenceManager preferenceManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(getActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSignupBinding.inflate(inflater, container, false);
        setupListeners();
        return binding.getRoot();
    }

    // Setup listeners for various UI elements
    // Метод для переключения видимости пароля
    private void togglePasswordVisibility(EditText passwordField, boolean isConfirmPassword) {
        if (passwordField.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)) {
            passwordField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            if (isConfirmPassword) {
                // Устанавливаем иконку скрытия для поля подтверждения пароля
                binding.showConfirmpassword.setImageResource(R.drawable.show);
            } else {
                // Устанавливаем иконку скрытия для поля основного пароля
                binding.showPassword.setImageResource(R.drawable.show);
            }
        } else {
            passwordField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            if (isConfirmPassword) {
                // Устанавливаем иконку показа для поля подтверждения пароля
                binding.showConfirmpassword.setImageResource(R.drawable.hide);
            } else {
                // Устанавливаем иконку показа для поля основного пароля
                binding.showPassword.setImageResource(R.drawable.hide);
            }
        }
        passwordField.setSelection(passwordField.getText().length()); // Устанавливаем курсор в конец
    }

    private void setupListeners() {
        binding.signupRedirectText.setOnClickListener(v -> {
            getFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AuthFragment())
                    .addToBackStack(null)
                    .commit();
        });



        // Слушатель для кнопки регистрации
        binding.buttonLogin.setOnClickListener(v -> {
            if (isValidSignDetails()) {
                checkUserInDatabase();
            }
        });

        // Переключение видимости пароля
        binding.showPassword.setOnClickListener(v -> togglePasswordVisibility(binding.loginPassword, false));

        // Переключение видимости подтверждения пароля
        binding.showConfirmpassword.setOnClickListener(v -> togglePasswordVisibility(binding.loginConfirmpassword, true));
    }






    // Validate sign up details
    private boolean isValidSignDetails() {
        if (binding.loginUsername.getText().toString().trim().isEmpty()) {
            showToast("Введите имя пользователя");
            return false;
        } else if (!binding.signupEmail.getText().toString().trim().matches(".+@.+\\..+")) {
            showToast("Введите корректный email");
            return false;
        } else if (binding.loginPassword.getText().toString().length() < 6) {
            showToast("Пароль должен содержать минимум 6 символов");
            return false;
        } else if (!binding.loginPassword.getText().toString().equals(binding.loginConfirmpassword.getText().toString())) {
            showToast("Пароли не совпадают");
            return false;
        }
        return true;
    }

    // Check if user exists in the database
    private void checkUserInDatabase() {
        db.collection(Constanst.KEY_COLLECTION_USERS)
                .whereEqualTo(Constanst.KEY_EMAIL, binding.signupEmail.getText().toString()) // Проверяем по email
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().getDocuments().size() > 0) {
                        DocumentSnapshot documentSnapshot = task.getResult().getDocuments().get(0);
                        String userId = documentSnapshot.getId();
                        saveUserDataLocally(userId, binding.loginUsername.getText().toString());
                        navigateToMainScreen();
                    } else {
                        registerUser(); // Если пользователь не найден, регистрируем нового
                    }
                })
                .addOnFailureListener(e -> showToast("Ошибка проверки пользователя: " + e.getMessage()));
    }


    // Register the new user
    private void registerUser() {
        HashMap<String, Object> user = new HashMap<>();
        user.put(Constanst.KEY_NAME, binding.loginUsername.getText().toString());
        user.put(Constanst.KEY_EMAIL, binding.signupEmail.getText().toString());
        user.put(Constanst.KEY_PASSWORD, binding.loginPassword.getText().toString());

        String role = binding.adminCode.getText().toString().equals(YOUR_ADMIN_CODE) ? Constanst.KEY_ADMIN_ROLE : Constanst.KEY_USER_ROLE;
        user.put(Constanst.KEY_ROLE, role);

        db.collection(Constanst.KEY_COLLECTION_USERS)
                .add(user)
                .addOnSuccessListener(documentReference -> {
                    String userId = documentReference.getId();
                    saveUserDataLocally(userId, binding.loginUsername.getText().toString());
                    setInitialBalance(userId); // Устанавливаем начальный баланс
                    navigateToMainScreen();
                })
                .addOnFailureListener(e -> showToast("Ошибка регистрации: " + e.getMessage()));
    }
    private void setInitialBalance(String userId) {
        long initialCapital = 100L; // Начальный капитал
        HashMap<String, Object> balanceData = new HashMap<>();
        balanceData.put(Constanst.KEY_BALANCE, initialCapital);
        balanceData.put(Constanst.KEY_USER_ID, userId); // Используем константу для userId

        // Записываем данные в коллекцию KEY_COLLECTION_SUBSCRIPTION
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .document(userId) // Используем userId как идентификатор документа
                .set(balanceData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    showToast("Начальный капитал установлен: " + initialCapital);
                    navigateToMainScreen();
                })
                .addOnFailureListener(e -> showToast("Ошибка установки начального капитала: " + e.getMessage()));
    }



    // Save user data locally
    private void saveUserDataLocally(String userId, String userName) {
        preferenceManager.putString(Constanst.KEY_USER_ID, userId);
        preferenceManager.putString(Constanst.KEY_NAME, userName);
    }

    // Navigate to the main screen
    private void navigateToMainScreen() {
        getFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new AuthFragment())
                .addToBackStack(null) // Это нужно, чтобы пользователь мог вернуться назад
                .commit();
    }

    private void showToast(String message) {
        Toast.makeText(getActivity(), message, Toast.LENGTH_SHORT).show();
    }
}