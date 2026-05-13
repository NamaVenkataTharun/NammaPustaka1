package com.nammapustaka;

import android.annotation.SuppressLint;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int GREEN = Color.rgb(36, 115, 91);
    private static final int GREEN_DARK = Color.rgb(25, 82, 65);
    private static final int MINT = Color.rgb(219, 239, 229);
    private static final int INK = Color.rgb(37, 42, 48);
    private static final int PAPER = Color.rgb(247, 243, 234);
    private static final int CARD = Color.rgb(255, 252, 246);
    private static final int MUTED = Color.rgb(90, 98, 103);
    private static final int BORDER = Color.rgb(220, 212, 196);
    private static final int RED = Color.rgb(190, 45, 48);
    private static final int GOLD = Color.rgb(197, 139, 43);
    private static final int VOICE_REQUEST = 41;
    private static final int QR_CAMERA_REQUEST = 42;
    private static final int CAMERA_PERMISSION_REQUEST = 43;
    private static final String AUTH_PREFS = "namma_pustaka_auth";

    private LibraryRepository repository;
    private String role = "";
    private boolean kannada = false;
    private EditText searchInput;
    private EditText loginUsernameInput;
    private EditText loginPasswordInput;
    private EditText borrowCodeInput;
    private String selectedLoginRole = "Student";
    private int catalogContentStart = 6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repository = new LibraryRepository(this);
        seedData();
        repository.syncBooksFromServer();
        showLogin();
    }

    private void seedData() {
        if (!repository.getDao().getAllBooks().isEmpty()) return;

        repository.getDao().insertStudent(new Student("S001", "Asha", 1180));
        repository.getDao().insertStudent(new Student("S002", "Ravi", 940));
        repository.getDao().insertStudent(new Student("S003", "Meena", 760));

        repository.getDao().insertBook(new Book("B001", "Malgudi Days", "R. K. Narayan", "Story", "English", 194, 4.8f,
                "Short stories about childhood, friendship, and everyday life in a small Indian town.",
                "ಸಣ್ಣ ಪಟ್ಟಣದ ಜೀವನ, ಸ್ನೇಹ ಮತ್ತು ಬಾಲ್ಯದ ನೆನಪುಗಳ ಕಥೆಗಳು.", true));
        repository.getDao().insertBook(new Book("B002", "Panchatantra", "Vishnu Sharma", "Story", "Kannada", 120, 4.6f,
                "Animal fables that teach practical wisdom through simple stories.",
                "ಸರಳ ಕಥೆಗಳ ಮೂಲಕ ಜೀವನ ಬುದ್ಧಿ ಕಲಿಸುವ ನೀತಿ ಕಥೆಗಳು.", true));
        repository.getDao().insertBook(new Book("B003", "Wings of Fire", "A. P. J. Abdul Kalam", "Biography", "English", 180, 4.9f,
                "The inspiring journey of Dr. Kalam from a small town to India's space and missile programs.",
                "ಡಾ. ಕಲಾಂ ಅವರ ಬಾಲ್ಯದಿಂದ ವಿಜ್ಞಾನ ಸಾಧನೆಯವರೆಗೆ ಪ್ರೇರಣಾದಾಯಕ ಪ್ರಯಾಣ.", true));
        repository.getDao().insertBook(new Book("B004", "Simple Science", "School Library", "Science", "English", 96, 4.2f,
                "Easy experiments and explanations for curious middle-school readers.",
                "ಕುತೂಹಲ ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಸರಳ ವಿಜ್ಞಾನ ಪ್ರಯೋಗಗಳು ಮತ್ತು ವಿವರಣೆಗಳು.", false));
        repository.getDao().insertBook(new Book("B005", "Karnataka History", "State Board", "History", "Kannada", 150, 4.1f,
                "A student-friendly guide to Karnataka's dynasties, culture, and freedom movement.",
                "ಕರ್ನಾಟಕದ ರಾಜವಂಶ, ಸಂಸ್ಕೃತಿ ಮತ್ತು ಸ್ವಾತಂತ್ರ್ಯ ಹೋರಾಟದ ಪರಿಚಯ.", true));
    }

    @SuppressLint("SetTextI18n")
    private void showLogin() {
        role = "";
        loginUsernameInput = null;
        loginPasswordInput = null;
        selectedLoginRole = "Student";

        int deepBlue = Color.rgb(20, 64, 128);
        int softBlue = Color.rgb(232, 241, 255);
        int surface = loginSurface();
        int text = loginText();
        int muted = loginMuted();

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(22));
        page.setBackground(loginBackground());

        LinearLayout logo = new LinearLayout(this);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.setGravity(Gravity.CENTER);
        logo.setPadding(dp(18), dp(14), dp(18), dp(14));
        logo.setBackground(rounded(softBlue, 30, Color.rgb(198, 222, 255)));
        logo.setElevation(dp(4));
        TextView logoBook = new TextView(this);
        logoBook.setText("BOOK  * AI");
        logoBook.setTextColor(deepBlue);
        logoBook.setTypeface(Typeface.DEFAULT_BOLD);
        logoBook.setTextSize(20);
        logoBook.setGravity(Gravity.CENTER);
        TextView logoSpark = new TextView(this);
        logoSpark.setText("Smart rural library");
        logoSpark.setTextColor(GREEN_DARK);
        logoSpark.setTextSize(12);
        logoSpark.setGravity(Gravity.CENTER);
        logo.addView(logoBook);
        logo.addView(logoSpark);
        page.addView(logo, centeredParams(ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView appName = textView("Namma-Pustaka", 30, text, true);
        appName.setGravity(Gravity.CENTER);
        page.addView(appName, centeredParams(ViewGroup.LayoutParams.MATCH_PARENT));

        TextView appFullName = textView("AI Smart Library", 14, muted, false);
        appFullName.setGravity(Gravity.CENTER);
        page.addView(appFullName, centeredParams(ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(16));
        card.setBackground(rounded(surface, 24, isDarkMode() ? Color.rgb(48, 58, 70) : Color.rgb(224, 232, 242)));
        card.setElevation(dp(8));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, dp(20), 0, dp(12));

        card.addView(textView("Welcome Back", 24, text, true));
        card.addView(textView("Smart Library for Rural Schools", 14, muted, false));

        TextInputLayout emailLayout = materialInput("Email / Student ID", false);
        loginUsernameInput = (EditText) emailLayout.getEditText();
        card.addView(emailLayout);

        TextInputLayout passwordLayout = materialInput("Password", true);
        loginPasswordInput = (EditText) passwordLayout.getEditText();
        card.addView(passwordLayout);

        TextView roleLabel = textView("Role Selection", 14, text, true);
        LinearLayout.LayoutParams roleLabelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        roleLabelParams.setMargins(0, dp(6), 0, dp(4));
        card.addView(roleLabel, roleLabelParams);
        card.addView(roleSelector());

        MaterialButton loginButton = materialActionButton("Login", true);
        loginButton.setOnClickListener(v -> attemptLogin(selectedLoginRole));
        card.addView(loginButton);

        LinearLayout linkRow = new LinearLayout(this);
        linkRow.setOrientation(LinearLayout.HORIZONTAL);
        linkRow.setGravity(Gravity.CENTER);
        linkRow.addView(textButton("Forgot Password", v -> toast("Ask your teacher to reset your password.")), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        linkRow.addView(textButton("Register Now", v -> showRegister(selectedLoginRole)), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(linkRow);

        page.addView(card, cardParams);

        page.addView(libraryIllustration());
        TextView footer = textView("Powered by GenAI", 12, muted, false);
        footer.setGravity(Gravity.CENTER);
        page.addView(footer, centeredParams(ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(wrap(page));
    }

    private TextInputLayout materialInput(String hint, boolean password) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(hint);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        layout.setBoxCornerRadii(dp(16), dp(16), dp(16), dp(16));
        layout.setBoxStrokeColor(Color.rgb(20, 64, 128));
        layout.setHintTextColor(ColorStateList.valueOf(loginMuted()));
        if (password) {
            layout.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        }
        TextInputEditText edit = new TextInputEditText(this);
        edit.setSingleLine(true);
        edit.setTextColor(loginText());
        edit.setHintTextColor(loginMuted());
        edit.setInputType(password
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL);
        layout.addView(edit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(12), 0, dp(2));
        layout.setLayoutParams(params);
        return layout;
    }

    private RadioGroup roleSelector() {
        RadioGroup group = new RadioGroup(this);
        group.setOrientation(LinearLayout.HORIZONTAL);
        group.setPadding(0, 0, 0, dp(8));
        MaterialRadioButton student = roleOption("Student", true);
        MaterialRadioButton teacher = roleOption("Teacher", false);
        student.setId(View.generateViewId());
        teacher.setId(View.generateViewId());
        group.addView(student, new RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        group.addView(teacher, new RadioGroup.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> selectedLoginRole = checkedId == teacher.getId() ? "Teacher" : "Student");
        return group;
    }

    private MaterialRadioButton roleOption(String label, boolean checked) {
        MaterialRadioButton radio = new MaterialRadioButton(this);
        radio.setText(label);
        radio.setTextSize(15);
        radio.setTypeface(Typeface.DEFAULT_BOLD);
        radio.setTextColor(loginText());
        radio.setButtonTintList(ColorStateList.valueOf(Color.rgb(36, 115, 91)));
        radio.setChecked(checked);
        return radio;
    }

    private MaterialButton materialActionButton(String text, boolean primary) {
        MaterialButton button = new MaterialButton(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setCornerRadius(dp(18));
        button.setMinHeight(dp(54));
        button.setTextColor(primary ? Color.WHITE : Color.rgb(20, 64, 128));
        button.setBackgroundTintList(ColorStateList.valueOf(primary
                ? Color.rgb(20, 64, 128)
                : isDarkMode() ? Color.rgb(28, 36, 48) : Color.WHITE));
        if (!primary) {
            button.setStrokeWidth(dp(1));
            button.setStrokeColor(ColorStateList.valueOf(Color.rgb(178, 205, 237)));
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(12), 0, dp(4));
        button.setLayoutParams(params);
        return button;
    }

    private MaterialButton textButton(String text, View.OnClickListener listener) {
        MaterialButton button = new MaterialButton(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextColor(Color.rgb(36, 115, 91));
        button.setBackgroundColor(Color.TRANSPARENT);
        button.setElevation(0);
        button.setOnClickListener(listener);
        return button;
    }

    private LinearLayout libraryIllustration() {
        LinearLayout shelf = new LinearLayout(this);
        shelf.setOrientation(LinearLayout.HORIZONTAL);
        shelf.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        shelf.setPadding(dp(18), dp(10), dp(18), dp(12));
        shelf.setBackground(rounded(isDarkMode() ? Color.rgb(25, 32, 42) : Color.rgb(244, 248, 255), 20,
                isDarkMode() ? Color.rgb(46, 56, 68) : Color.rgb(224, 232, 242)));
        int[] colors = {Color.rgb(20, 64, 128), Color.rgb(36, 115, 91), Color.rgb(80, 134, 196), Color.rgb(197, 139, 43)};
        for (int i = 0; i < 8; i++) {
            TextView book = new TextView(this);
            book.setBackground(rounded(colors[i % colors.length], 6, colors[i % colors.length]));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(18), dp(38 + (i % 3) * 8));
            params.setMargins(dp(3), 0, dp(3), 0);
            shelf.addView(book, params);
        }
        LinearLayout.LayoutParams shelfParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        shelfParams.setMargins(0, dp(4), 0, dp(12));
        shelf.setLayoutParams(shelfParams);
        return shelf;
    }

    private TextView textView(String text, int size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setLetterSpacing(0);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(3), 0, dp(3));
        return tv;
    }

    private LinearLayout.LayoutParams centeredParams(int width) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.setMargins(0, dp(4), 0, dp(2));
        return params;
    }

    private GradientDrawable loginBackground() {
        return gradient(isDarkMode() ? Color.rgb(12, 18, 28) : Color.WHITE,
                isDarkMode() ? Color.rgb(19, 42, 51) : Color.rgb(230, 242, 255), 0);
    }

    private GradientDrawable gradient(int start, int end, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{start, end});
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private int loginSurface() {
        return isDarkMode() ? Color.rgb(20, 27, 38) : Color.WHITE;
    }

    private int loginText() {
        return isDarkMode() ? Color.rgb(238, 243, 250) : Color.rgb(24, 32, 44);
    }

    private int loginMuted() {
        return isDarkMode() ? Color.rgb(174, 185, 199) : Color.rgb(89, 101, 116);
    }

    private boolean isDarkMode() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private void showRegister(String selectedRole) {
        role = "";
        loginUsernameInput = null;
        loginPasswordInput = null;
        LinearLayout page = page(selectedRole + " Registration", "Create your account first");
        page.addView(backRowToLogin());

        LinearLayout registerPanel = panel();
        registerPanel.addView(title("Create " + selectedRole + " Account"));
        registerPanel.addView(small("Enter a username and password. After registration, the login page will open."));

        loginUsernameInput = input("Username");
        loginUsernameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL);
        registerPanel.addView(loginUsernameInput);

        loginPasswordInput = input("Password");
        loginPasswordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        registerPanel.addView(loginPasswordInput);

        registerPanel.addView(button("Register " + selectedRole, v -> registerUser(selectedRole)));
        registerPanel.addView(button("Go to Login", v -> showPasswordLogin(selectedRole, cleanUsername())));
        page.addView(registerPanel);
        setContentView(wrap(page));
    }

    private void showPasswordLogin(String selectedRole, String username) {
        role = "";
        loginUsernameInput = null;
        loginPasswordInput = null;
        LinearLayout page = page(selectedRole + " Login", "Login using your password");
        page.addView(backRowToLogin());

        LinearLayout loginPanel = panel();
        loginPanel.addView(title("Password Login"));
        loginPanel.addView(small("Use the username and password you created during registration."));

        loginUsernameInput = input("Username");
        loginUsernameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL);
        loginUsernameInput.setText(username);
        loginPanel.addView(loginUsernameInput);

        loginPasswordInput = input("Password");
        loginPasswordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        loginPanel.addView(loginPasswordInput);

        loginPanel.addView(button("Login as " + selectedRole, v -> attemptLogin(selectedRole)));
        loginPanel.addView(button("Register New " + selectedRole, v -> showRegister(selectedRole)));
        page.addView(loginPanel);
        setContentView(wrap(page));
    }

    private void attemptLogin(String selectedRole) {
        String username = cleanUsername();
        String password = loginPasswordInput == null ? "" : loginPasswordInput.getText().toString().trim();
        if (username.length() == 0 || password.length() == 0) {
            toast("Enter username and password");
            return;
        }
        if (!isRegistered(selectedRole, username)) {
            toast("Please register first as " + selectedRole);
            return;
        }
        String savedPassword = getSavedPassword(selectedRole, username);
        if (!password.equals(savedPassword)) {
            toast("Wrong username or password");
            return;
        }
        role = selectedRole;
        loginUsernameInput = null;
        loginPasswordInput = null;
        showDashboard();
    }

    private void registerUser(String selectedRole) {
        String username = cleanUsername();
        String password = loginPasswordInput == null ? "" : loginPasswordInput.getText().toString().trim();
        if (username.length() < 3) {
            toast("Username must be at least 3 characters");
            return;
        }
        if (password.length() < 6) {
            toast("Password must be at least 6 characters");
            return;
        }
        SharedPreferences prefs = getSharedPreferences(AUTH_PREFS, MODE_PRIVATE);
        String key = authKey(selectedRole, username);
        if (prefs.contains(key)) {
            toast(selectedRole + " already registered. Please login.");
            showPasswordLogin(selectedRole, username);
            return;
        }
        prefs.edit().putString(key, password).apply();
        toast(selectedRole + " registered. Now login using your password.");
        showPasswordLogin(selectedRole, username);
    }

    private String cleanUsername() {
        return loginUsernameInput == null ? "" : loginUsernameInput.getText().toString().trim().toLowerCase(Locale.US);
    }

    private String getSavedPassword(String selectedRole, String username) {
        return getSharedPreferences(AUTH_PREFS, MODE_PRIVATE).getString(authKey(selectedRole, username), "");
    }

    private boolean isRegistered(String selectedRole, String username) {
        return getSharedPreferences(AUTH_PREFS, MODE_PRIVATE).contains(authKey(selectedRole, username));
    }

    private String authKey(String selectedRole, String username) {
        return selectedRole.toLowerCase(Locale.US) + "_" + username;
    }

    private void showDashboard() {
        if (role.length() == 0) {
            showLogin();
            return;
        }
        LinearLayout page = page(role + " Dashboard", kannada ? "ನಮ್ಮ-ಪುಸ್ತಕ" : "Namma-Pustaka");
        page.addView(statsPanel());
        page.addView(title("Step-by-Step Navigation"));
        page.addView(row(button("1. Open Catalog", v -> showCatalog()), button("2. QR Borrow", v -> showBorrow())));
        page.addView(row(button("3. Reviews", v -> showReviews()), button("4. AI Features", v -> showAi())));
        page.addView(row(button("5. Notifications", v -> showNotifications()), button("6. Leaderboard", v -> showLeaderboard())));
        if ("Teacher".equals(role)) {
            page.addView(row(button("7. Add Book", v -> showBookForm(null)), button("8. Manage Books", v -> showCatalog())));
        }
        page.addView(row(button(kannada ? "English" : "Kannada", v -> {
            kannada = !kannada;
            showDashboard();
        }), button("Logout", v -> showLogin())));
        setContentView(wrap(page));
    }

    private void showCatalog() {
        LinearLayout page = page("Book Catalog", "Search by book name, author, or category");
        page.addView(backRow());
        if ("Teacher".equals(role)) {
            page.addView(button("Add New Book", v -> showBookForm(null)));
        }

        searchInput = input("Search Book");
        page.addView(searchInput);
        page.addView(row(button("Search", v -> renderCatalog(page)), button("Voice", v -> startVoiceSearch())));

        Spinner category = new Spinner(this);
        category.setPadding(dp(10), dp(6), dp(10), dp(6));
        category.setBackground(rounded(Color.WHITE, 14, BORDER));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All Categories", "Story", "Science", "History", "Biography", "Kannada", "English"});
        category.setAdapter(adapter);
        page.addView(category);
        catalogContentStart = page.getChildCount();
        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                searchInput.setText(position == 0 ? "" : adapter.getItem(position));
                renderCatalog(page);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        renderCatalog(page);
        setContentView(wrap(page));
    }

    private void renderCatalog(LinearLayout page) {
        while (page.getChildCount() > catalogContentStart) {
            page.removeViewAt(catalogContentStart);
        }
        String q = searchInput == null ? "" : searchInput.getText().toString().trim().toLowerCase(Locale.US);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(1);
        grid.setUseDefaultMargins(false);
        int shown = 0;
        List<Book> books = repository.getDao().getAllBooks();
        for (Book book : books) {
            if (!matches(book, q)) continue;
            grid.addView(bookCard(book));
            shown++;
        }
        if (shown == 0) {
            LinearLayout empty = panel();
            empty.addView(title("No books found"));
            empty.addView(body("Try another book name, author, category, Kannada, or English."));
            grid.addView(empty);
        }
        page.addView(grid);
    }

    private boolean matches(Book book, String q) {
        return q.isEmpty()
                || book.title.toLowerCase(Locale.US).contains(q)
                || book.author.toLowerCase(Locale.US).contains(q)
                || book.category.toLowerCase(Locale.US).contains(q)
                || book.language.toLowerCase(Locale.US).contains(q);
    }

    private View bookCard(Book book) {
        LinearLayout card = panel();
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView cover = new TextView(this);
        cover.setText(book.title.substring(0, 1));
        cover.setGravity(Gravity.CENTER);
        cover.setTextColor(Color.WHITE);
        cover.setTextSize(28);
        cover.setTypeface(Typeface.DEFAULT_BOLD);
        cover.setBackground(rounded(colorFor(book.category), 14, colorFor(book.category)));
        top.addView(cover, new LinearLayout.LayoutParams(dp(78), dp(105)));

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(12), 0, 0, 0);
        info.addView(title(book.title));
        info.addView(small(book.author + " | " + book.category + " | " + book.language));
        info.addView(body((kannada && book.kannadaSummary.length() > 0) ? book.kannadaSummary : book.summary));
        info.addView(small("Rating: " + String.format(Locale.US, "%.1f", book.rating) + " stars | Pages: " + book.pages + " | QR: " + book.id));
        info.addView(statusPill(book.available ? "Available" : "Issued", book.available ? GREEN : RED));
        top.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(top);

        if ("Teacher".equals(role)) {
            card.addView(row(button("Edit", v -> showBookForm(book)), button("Delete", v -> confirmDelete(book))));
        } else {
            card.addView(row(button("Borrow", v -> issueBook(book.id)), button("Review", v -> reviewBook(book))));
        }
        return card;
    }

    private void showBookForm(Book existing) {
        if (!"Teacher".equals(role)) {
            toast("Only teacher can add or edit books");
            showDashboard();
            return;
        }
        LinearLayout page = page(existing == null ? "Add New Book" : "Edit Book", "Teacher book management");
        page.addView(backRow());
        EditText title = input("Book Name");
        EditText author = input("Author");
        EditText category = input("Category");
        EditText language = input("Language");
        EditText pages = input("Pages");
        EditText summary = input("Summary");
        EditText kannadaSummary = input("Kannada Summary");
        if (existing != null) {
            title.setText(existing.title);
            author.setText(existing.author);
            category.setText(existing.category);
            language.setText(existing.language);
            pages.setText(String.valueOf(existing.pages));
            summary.setText(existing.summary);
            kannadaSummary.setText(existing.kannadaSummary);
        }
        page.addView(title); page.addView(author); page.addView(category); page.addView(language);
        page.addView(pages); page.addView(summary); page.addView(kannadaSummary);
        page.addView(button("Save Book", v -> {
            if (title.getText().toString().trim().isEmpty()) {
                toast("Book name is required");
                return;
            }
            int safePages = parsePages(pages.getText().toString());
            if (existing == null) {
                repository.addBook(new Book("B" + String.format(Locale.US, "%03d", repository.getDao().getAllBooks().size() + 1),
                        title.getText().toString(), author.getText().toString(), category.getText().toString(),
                        language.getText().toString(), safePages, 4.0f, summary.getText().toString(),
                        kannadaSummary.getText().toString(), true));
            } else {
                existing.title = title.getText().toString();
                existing.author = author.getText().toString();
                existing.category = category.getText().toString();
                existing.language = language.getText().toString();
                existing.pages = safePages;
                existing.summary = summary.getText().toString();
                existing.kannadaSummary = kannadaSummary.getText().toString();
                repository.getDao().updateBook(existing);
            }
            showCatalog();
        }));
        setContentView(wrap(page));
    }

    private int parsePages(String value) {
        try {
            return Math.max(1, Integer.parseInt(value.trim()));
        } catch (Exception ignored) {
            return 1;
        }
    }

    private void confirmDelete(Book book) {
        if (!"Teacher".equals(role)) {
            toast("Only teacher can delete books");
            showDashboard();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage("Delete " + book.title + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    repository.getDao().deleteBook(book);
                    showCatalog();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBorrow() {
        LinearLayout page = page("QR Borrow System", "Scan or enter a book QR code");
        page.addView(backRow());
        borrowCodeInput = input("QR Code / Book ID, example B001");
        page.addView(borrowCodeInput);
        page.addView(button("Scan with Camera", v -> startQrCamera()));
        page.addView(row(button("Issue Book", v -> issueBook(borrowCodeInput.getText().toString())),
                button("Return Book", v -> returnBook(borrowCodeInput.getText().toString()))));
        page.addView(small("Point the camera at a QR or barcode that contains a book ID like B001."));
        page.addView(title("Borrow History"));
        List<BorrowRecord> history = repository.getDao().getBorrowHistory();
        for (BorrowRecord record : history) {
            TextView item = body(record.studentName + " - " + record.bookTitle + " - " + record.action + " - " + record.dateText);
            if (record.overdue) item.setTextColor(RED);
            page.addView(item);
        }
        setContentView(wrap(page));
    }

    private void startQrCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST);
            return;
        }
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) == null) {
            toast("No camera app found");
            return;
        }
        startActivityForResult(intent, QR_CAMERA_REQUEST);
    }

    @SuppressWarnings("deprecation")
    private void scanCapturedQr(Intent data) {
        if (data == null || data.getExtras() == null || !(data.getExtras().get("data") instanceof Bitmap)) {
            toast("No camera image captured");
            return;
        }
        Bitmap bitmap = (Bitmap) data.getExtras().get("data");
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_CODE_128, Barcode.FORMAT_CODE_39)
                .build();
        BarcodeScanner scanner = BarcodeScanning.getClient(options);
        scanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    if (barcodes.isEmpty() || barcodes.get(0).getRawValue() == null) {
                        toast("No QR code found. Try closer and brighter.");
                        return;
                    }
                    handleScannedCode(barcodes.get(0).getRawValue());
                })
                .addOnFailureListener(error -> toast("Scanner failed. Try again."));
    }

    private void handleScannedCode(String rawCode) {
        String code = rawCode.trim();
        if (borrowCodeInput != null) {
            borrowCodeInput.setText(code);
        }
        Book book = findBook(code);
        if (book == null) {
            toast("Scanned: " + code);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Scanned " + book.title)
                .setMessage("Book ID: " + book.id + "\nStatus: " + (book.available ? "Available" : "Issued"))
                .setPositiveButton(book.available ? "Issue Book" : "Return Book", (dialog, which) -> {
                    if (book.available) {
                        issueBook(code);
                    } else {
                        returnBook(code);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void issueBook(String code) {
        Book book = findBook(code);
        if (book == null) {
            toast("Book not found");
            return;
        }
        if (!book.available) {
            toast("Book already issued");
            return;
        }
        book.available = false;
        String studentName = repository.getDao().getAllStudents().get(0).name;
        repository.syncBorrowRecord(new BorrowRecord(studentName, book.title, "Issued", false));
        repository.getDao().updateBook(book);
        toast("Issued: " + book.title);
        showBorrow();
    }

    private void returnBook(String code) {
        Book book = findBook(code);
        if (book == null) {
            toast("Book not found");
            return;
        }
        book.available = true;
        String studentName = repository.getDao().getAllStudents().get(0).name;
        repository.syncBorrowRecord(new BorrowRecord(studentName, book.title, "Returned", false));
        repository.getDao().updateBook(book);
        toast("Returned: " + book.title);
        showBorrow();
    }

    private Book findBook(String code) {
        List<Book> books = repository.getDao().getAllBooks();
        for (Book book : books) {
            if (book.id.equalsIgnoreCase(code.trim())) return book;
        }
        return null;
    }

    private void showReviews() {
        LinearLayout page = page("Review & Rating", "Star ratings and student feedback");
        page.addView(backRow());
        List<Book> books = repository.getDao().getAllBooks();
        for (Book book : books) {
            LinearLayout card = panel();
            card.addView(title(book.title));
            List<Review> bookReviews = repository.getDao().getReviewsForBook(book.id);
            if (bookReviews == null || bookReviews.isEmpty()) {
                card.addView(small("No student reviews yet."));
            } else {
                for (Review review : bookReviews) {
                    card.addView(body(review.stars + " stars - " + review.text));
                }
            }
            card.addView(button("Add Feedback", v -> reviewBook(book)));
            page.addView(card);
        }
        setContentView(wrap(page));
    }

    private void reviewBook(Book book) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), 0);
        EditText stars = input("Star Rating 1-5");
        stars.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText text = input("One-sentence review");
        form.addView(stars);
        form.addView(text);
        new AlertDialog.Builder(this)
                .setTitle("Review " + book.title)
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {
                    int rating = Math.min(5, Math.max(1, parsePages(stars.getText().toString())));
                    Review review = new Review(book.id, rating, text.getText().toString());
                    repository.syncReview(review);
                    book.rating = ((book.rating + rating) / 2f);
                    repository.getDao().updateBook(book);
                    toast("Review saved");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAi() {
        LinearLayout page = page("AI Features", "Kannada summaries, recommendations, chatbot, voice search");
        page.addView(backRow());
        page.addView(button("AI Kannada Summary", v -> showAiSummary()));
        page.addView(button("AI Recommendations", v -> showRecommendations()));
        page.addView(button("AI Chatbot", v -> showChatbot()));
        page.addView(button("Voice Search", v -> startVoiceSearch()));
        page.addView(small("Production AI integration point: replace the local helper text with Gemini or OpenAI API calls."));
        setContentView(wrap(page));
    }

    private void showAiSummary() {
        List<Book> books = repository.getDao().getAllBooks();
        if (books.isEmpty()) return;
        Book book = books.get(0);
        message("AI Kannada Summary", book.title + "\n\n" + book.kannadaSummary);
    }

    private void showRecommendations() {
        StringBuilder out = new StringBuilder();
        List<Book> books = repository.getDao().getAllBooks();
        for (Book book : books) {
            if (book.available && book.rating >= 4.5f) {
                out.append(book.title).append(" - ").append(book.category).append("\n");
            }
        }
        message("AI Recommendations", out.length() == 0 ? "No matching recommendations today." : out.toString());
    }

    private void showChatbot() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        EditText question = input("Ask about books, due date, or categories");
        form.addView(question);
        new AlertDialog.Builder(this)
                .setTitle("AI Library Chatbot")
                .setView(form)
                .setPositiveButton("Ask", (dialog, which) -> {
                    String q = question.getText().toString().toLowerCase(Locale.US);
                    String answer = q.contains("science")
                            ? "Try Simple Science. It is available in the Science category."
                            : q.contains("due")
                            ? "Books are due in 14 days. Overdue alerts turn red."
                            : "You can search by book name, author, category, Kannada, or English.";
                    message("Chatbot Answer", answer);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showNotifications() {
        LinearLayout page = page("Notifications", "Due date reminders and alerts");
        page.addView(backRow());
        page.addView(alert("Due Date Reminder", "Malgudi Days is due tomorrow."));
        page.addView(alert("Overdue Alert", "Simple Science is overdue. Status is highlighted in red.", true));
        page.addView(alert("New Book Notification", "New Kannada story books added this week."));
        setContentView(wrap(page));
    }

    private View alert(String heading, String text) {
        return alert(heading, text, false);
    }

    private View alert(String heading, String text, boolean overdue) {
        LinearLayout item = panel();
        TextView h = title(heading);
        if (overdue) h.setTextColor(RED);
        item.addView(h);
        item.addView(body(text));
        return item;
    }

    private void showLeaderboard() {
        LinearLayout page = page("Reading Leaderboard", "Top readers, monthly ranking, and statistics");
        page.addView(backRow());
        List<Student> students = repository.getDao().getAllStudents();
        List<Student> ranked = new ArrayList<>(students);
        Collections.sort(ranked, (a, b) -> b.pagesRead - a.pagesRead);
        int rank = 1;
        for (Student student : ranked) {
            page.addView(body(rank + ". " + student.name + " - " + student.pagesRead + " pages this month"));
            rank++;
        }
        List<Book> books = repository.getDao().getAllBooks();
        List<BorrowRecord> history = repository.getDao().getBorrowHistory();
        page.addView(small("Reading Statistics: " + books.size() + " books, " + history.size() + " transactions, " + totalPages() + " pages available."));
        setContentView(wrap(page));
    }

    private int totalPages() {
        int total = 0;
        List<Book> books = repository.getDao().getAllBooks();
        for (Book book : books) total += book.pages;
        return total;
    }

    @SuppressWarnings("deprecation")
    private void startVoiceSearch() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a book name, author, or category");
            startActivityForResult(intent, VOICE_REQUEST);
        } catch (Exception ex) {
            toast("Voice search is not available on this device");
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == QR_CAMERA_REQUEST && resultCode == RESULT_OK) {
            scanCapturedQr(data);
            return;
        }
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> words = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (words != null && !words.isEmpty()) {
                showCatalog();
                if (searchInput != null) {
                    searchInput.setText(words.get(0));
                }
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startQrCamera();
            } else {
                toast("Camera permission is needed to scan QR codes");
            }
        }
    }

    private LinearLayout statsPanel() {
        LinearLayout panel = panel();
        panel.addView(title("Library Snapshot"));
        List<Book> books = repository.getDao().getAllBooks();
        List<Student> students = repository.getDao().getAllStudents();
        panel.addView(row(metric("Books", String.valueOf(books.size()), GREEN), metric("Pages", String.valueOf(totalPages()), GOLD)));
        panel.addView(row(metric("Issued", String.valueOf(issuedCount()), RED), metric("Readers", String.valueOf(students.size()), Color.rgb(36, 91, 145))));
        return panel;
    }

    private int issuedCount() {
        int total = 0;
        List<Book> books = repository.getDao().getAllBooks();
        for (Book book : books) {
            if (!book.available) total++;
        }
        return total;
    }

    @SuppressLint("SetTextI18n")
    private TextView metric(String label, String value, int color) {
        TextView tv = new TextView(this);
        tv.setText(value + "\n" + label);
        tv.setTextColor(color);
        tv.setTextSize(15);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(10), dp(10), dp(10), dp(10));
        tv.setBackground(rounded(Color.WHITE, 14, BORDER));
        return tv;
    }

    private TextView chip(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(GREEN_DARK);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(13);
        tv.setPadding(dp(10), dp(8), dp(10), dp(8));
        tv.setBackground(rounded(MINT, 20, MINT));
        return tv;
    }

    private TextView statusPill(String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(12);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(10), dp(5), dp(10), dp(5));
        tv.setBackground(rounded(Color.WHITE, 18, color));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, 0);
        tv.setLayoutParams(params);
        return tv;
    }

    private GradientDrawable rounded(int fill, int radiusDp, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private LinearLayout page(String heading, String subheading) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(20), dp(18), dp(20));
        page.setBackgroundColor(PAPER);
        page.addView(header(heading));
        page.addView(small(subheading));
        return page;
    }

    private ScrollView wrap(View child) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(child);
        return scroll;
    }

    private LinearLayout backRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(button("Back", v -> showDashboard()));
        return row;
    }

    private LinearLayout backRowToLogin() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(button("Back", v -> showLogin()));
        return row;
    }

    private LinearLayout row(View left, View right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        leftParams.setMargins(0, dp(4), dp(6), dp(4));
        rightParams.setMargins(dp(6), dp(4), 0, dp(4));
        row.addView(left, leftParams);
        row.addView(right, rightParams);
        return row;
    }

    private LinearLayout panel() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.setBackground(rounded(CARD, 16, BORDER));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(8), 0, dp(8));
        card.setLayoutParams(params);
        return card;
    }

    private TextView header(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(INK);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(28);
        tv.setPadding(0, 0, 0, dp(8));
        return tv;
    }

    private TextView title(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(INK);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(18);
        return tv;
    }

    private TextView body(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(INK);
        tv.setTextSize(15);
        tv.setPadding(0, dp(4), 0, dp(4));
        return tv;
    }

    private TextView small(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(MUTED);
        tv.setTextSize(13);
        tv.setPadding(0, dp(3), 0, dp(8));
        return tv;
    }

    private EditText input(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(false);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
        input.setTextSize(15);
        input.setPadding(dp(14), dp(10), dp(14), dp(10));
        input.setBackground(rounded(Color.WHITE, 14, BORDER));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(6), 0, dp(8));
        input.setLayoutParams(params);
        return input;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setMinHeight(dp(48));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        button.setBackground(rounded(GREEN, 14, GREEN_DARK));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(6), 0, dp(6));
        button.setLayoutParams(params);
        return button;
    }

    private Button button(String label, View.OnClickListener listener) {
        Button button = button(label);
        button.setOnClickListener(listener);
        return button;
    }

    private int colorFor(String category) {
        if ("Science".equalsIgnoreCase(category)) return Color.rgb(36, 91, 145);
        if ("History".equalsIgnoreCase(category)) return Color.rgb(132, 84, 45);
        if ("Biography".equalsIgnoreCase(category)) return Color.rgb(119, 67, 138);
        return GREEN;
    }

    private void message(String title, String text) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton("OK", null).show();
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
