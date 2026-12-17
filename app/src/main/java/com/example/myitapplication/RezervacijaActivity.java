package com.example.myitapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RezervacijaActivity extends AppCompatActivity {
    public static final String EXTRA_DEVICE = "device";
    private EditText name, email, phone, problem;
    private Button dateButton, timeButton;
    private RadioGroup contact;
    private Spinner spinner;
    private String device, service, method;
    private int year = -1, month, day, hour = -1, minute;
    private boolean restoring;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rezervacija);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reservation_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        device = getIntent().getStringExtra(EXTRA_DEVICE);
        if (device == null) { finish(); return; }
        ((TextView) findViewById(R.id.title)).setText(getString(R.string.reservation_title, device));
        findViewById(R.id.back).setOnClickListener(v -> finish());
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.telephone);
        problem = findViewById(R.id.problem);
        dateButton = findViewById(R.id.date);
        timeButton = findViewById(R.id.time);
        spinner = findViewById(R.id.service);
        contact = findViewById(R.id.contact);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.service_types,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        service = adapter.getItem(0).toString();
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                service = parent.getItemAtPosition(position).toString();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { service = null; }
        });
        restoring = state != null;
        contact.setOnCheckedChangeListener((group, id) -> {
            RadioButton selected = group.findViewById(id);
            method = selected == null ? null : selected.getText().toString();
            if (!restoring && method != null) toast(getString(R.string.method_selected, method));
        });
        if (state != null) {
            year = state.getInt("year", -1); month = state.getInt("month"); day = state.getInt("day");
            hour = state.getInt("hour", -1); minute = state.getInt("minute");
            updateDate(); updateTime();
        }
        dateButton.setOnClickListener(v -> chooseDate());
        timeButton.setOnClickListener(v -> chooseTime());
        findViewById(R.id.submit).setOnClickListener(v -> validateAndConfirm());
    }

    @Override protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        restoring = false;
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("year", year); state.putInt("month", month); state.putInt("day", day);
        state.putInt("hour", hour); state.putInt("minute", minute);
    }

    private Calendar today() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c;
    }
    private Calendar selectedDate() {
        Calendar c = today(); c.set(year, month, day); return c;
    }
    private String dateText() {
        return new SimpleDateFormat(getString(R.string.date_format), Locale.getDefault()).format(selectedDate().getTime());
    }
    private String timeText() { return getString(R.string.time_format, hour, minute); }
    private void updateDate() { if (year != -1) dateButton.setText(dateText()); }
    private void updateTime() { if (hour != -1) timeButton.setText(timeText()); }

    private void chooseDate() {
        Calendar initial = year == -1 || selectedDate().before(today()) ? today() : selectedDate();
        DatePickerDialog dialog = new DatePickerDialog(this, (picker, y, m, d) -> {
            year = y; month = m; day = d; updateDate();
        }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(today().getTimeInMillis());
        dialog.show();
    }
    private void chooseTime() {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this, (picker, h, m) -> {
            hour = h; minute = m; updateTime();
        }, hour == -1 ? now.get(Calendar.HOUR_OF_DAY) : hour,
           hour == -1 ? now.get(Calendar.MINUTE) : minute, true).show();
    }
    private String text(EditText field) { return field.getText().toString().trim(); }
    private boolean require(EditText field) {
        if (!text(field).isEmpty()) return true;
        field.setError(getString(R.string.required)); field.requestFocus(); return false;
    }
    private void validateAndConfirm() {
        if (!require(name) || !require(email) || !require(phone) || !require(problem)) return;
        if (!Patterns.EMAIL_ADDRESS.matcher(text(email)).matches()) {
            email.setError(getString(R.string.invalid_email)); email.requestFocus(); return;
        }
        if (!text(phone).matches("[+0-9 ()\\-./]+") || text(phone).replaceAll("\\D", "").length() < 5) {
            phone.setError(getString(R.string.invalid_phone)); phone.requestFocus(); return;
        }
        if (year == -1) { toast(getString(R.string.missing_date)); return; }
        if (selectedDate().before(today())) { toast(getString(R.string.past_date)); return; }
        if (hour == -1) { toast(getString(R.string.missing_time)); return; }
        int checked = contact.getCheckedRadioButtonId();
        if (checked == -1) { toast(getString(R.string.missing_contact)); return; }
        method = ((RadioButton) contact.findViewById(checked)).getText().toString();
        service = spinner.getSelectedItem().toString();
        String contactValue = checked == R.id.contact_email ? text(email) : text(phone);
        String summary = getString(R.string.confirmation_summary, device, service, text(name),
                dateText(), timeText(), method, contactValue);
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmation_title)
                .setMessage(summary)
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.confirm, (dialog, which) -> toast(getString(R.string.success)))
                .show();
    }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
}
