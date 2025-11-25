package com.example.demo_login;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvDate, tabExpense, tabIncome;
    private EditText etExpenseValue, etNote;

    // Biến lưu trữ item hiện tại đang được chọn (để chỉ chọn 1)
    private LinearLayout selectedCategoryView = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ Views
        tvDate = findViewById(R.id.tv_selected_date);
        tabExpense = findViewById(R.id.tab_expense);
        tabIncome = findViewById(R.id.tab_income);
        etExpenseValue = findViewById(R.id.et_expense_value);
        etNote = findViewById(R.id.et_note);

        // 1. Thiết lập ngày hiện tại
        setDateToday();

        // 2. Thiết lập sự kiện chuyển Tab
        tabExpense.setOnClickListener(v -> selectTab(true));
        tabIncome.setOnClickListener(v -> selectTab(false));

        // Mặc định chọn Expense khi khởi động
        selectTab(true);

        // 3. Thiết lập sự kiện click cho các danh mục
        setupCategoryClickListeners();
    }

    private void setDateToday() {
        // Định dạng ngày giống trong hình: YYYY.MM.DD (Day)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd (EEE)", Locale.US);
        String currentDate = sdf.format(new Date());
        tvDate.setText(currentDate);
    }

    private void selectTab(boolean isExpense) {
        if (isExpense) {
            // Chọn Expense: Màu đậm và cập nhật nhãn
            tabExpense.setBackgroundResource(R.drawable.tab_selected_bg);
            tabIncome.setBackgroundResource(R.drawable.tab_unselected_bg);
            tabExpense.setTextColor(getResources().getColor(android.R.color.white));
            tabIncome.setTextColor(getResources().getColor(android.R.color.black));
            etExpenseValue.setHint("Nhập Chi phí");
        } else {
            // Chọn Income: Màu đậm và cập nhật nhãn
            tabExpense.setBackgroundResource(R.drawable.tab_unselected_bg);
            tabIncome.setBackgroundResource(R.drawable.tab_selected_bg);
            tabExpense.setTextColor(getResources().getColor(android.R.color.black));
            tabIncome.setTextColor(getResources().getColor(android.R.color.white));
            etExpenseValue.setHint("Nhập Thu nhập");
        }
        Toast.makeText(this, isExpense ? "Chọn Chi tiêu" : "Chọn Thu nhập", Toast.LENGTH_SHORT).show();
    }

    private void setupCategoryClickListeners() {
        View.OnClickListener categoryClickListener = v -> handleCategoryClick((LinearLayout) v);

        findViewById(R.id.cat_food).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_houseware).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_clothes).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_cosmetic).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_medical).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_education).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_transport).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_electric).setOnClickListener(categoryClickListener);
        findViewById(R.id.cat_exchange).setOnClickListener(categoryClickListener);
    }

    // Hàm sẽ được gọi khi bạn nhấp vào bất kỳ item danh mục nào
    private void handleCategoryClick(LinearLayout clickedView) {

        // Nếu có item khác đang được chọn, HỦY CHỌN item đó trước
        if (selectedCategoryView != null && selectedCategoryView != clickedView) {
            selectedCategoryView.setSelected(false);
            // Ẩn icon tích
            ImageView prevCheckedIcon = selectedCategoryView.findViewById(R.id.iv_checked);
            if (prevCheckedIcon != null) {
                prevCheckedIcon.setVisibility(View.GONE);
            }
        }

        // Chuyển đổi trạng thái chọn của item được click
        boolean isSelected = !clickedView.isSelected();
        clickedView.setSelected(isSelected);

        ImageView checkedIcon = clickedView.findViewById(R.id.iv_checked);

        if (isSelected) {
            selectedCategoryView = clickedView;
            // Hiển thị icon tích (iv_checked)
            if (checkedIcon != null) {
                checkedIcon.setVisibility(View.VISIBLE);
            }
            TextView categoryName = clickedView.findViewById(R.id.tv_category_name);
            Toast.makeText(this, "Đã chọn: " + categoryName.getText(), Toast.LENGTH_SHORT).show();

            // ⭐ Lấy ID của Category:
            // String categoryId = (String) clickedView.getTag();

        } else {
            selectedCategoryView = null;
            // Ẩn icon tích (iv_checked)
            if (checkedIcon != null) {
                checkedIcon.setVisibility(View.GONE);
            }
        }
    }
}