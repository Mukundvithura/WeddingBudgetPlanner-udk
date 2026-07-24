package com.example.weddingbudget;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.weddingbudget.databinding.ActivityMainBinding;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    // Fixed costs for each choice (index matches the spinner order)
    private final long[] venueCosts = {350_000, 1_200_000, 800_000, 50_000};
    private final long[] photoCosts = {50_000, 120_000, 250_000};
    private final long[] decorCosts = {75_000, 200_000, 500_000};

    // One slice color per expense category
    private final int[] sliceColors = {
            0xFF26A69A, // teal    - venue (was maroon, blended into the card background)
            0xFFC9A227, // gold    - food
            0xFF42A5F5, // blue    - photography
            0xFFE8574F, // coral   - decoration
            0xFFAB47BC, // purple  - bride outfit
            0xFF4CAF50, // green   - groom outfit
            0xFFFF9800, // orange  - jewelry
            0xFF78909C  // grey    - misc
    };

    private final NumberFormat indianFormat =
            NumberFormat.getInstance(Locale.forLanguageTag("en-IN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupSpinners();
        setupGuestSeekBar();

        binding.btnCalculate.setOnClickListener(v -> calculateBudget());
    }

    private void setupSpinners() {
        binding.spinnerVenue.setAdapter(makeAdapter(R.array.venue_types));
        binding.spinnerPhoto.setAdapter(makeAdapter(R.array.photo_packages));
        binding.spinnerDecor.setAdapter(makeAdapter(R.array.decor_types));
    }

    private ArrayAdapter<CharSequence> makeAdapter(int arrayRes) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void setupGuestSeekBar() {
        binding.seekGuests.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                binding.tvGuests.setText(getString(R.string.guests_label, guestCount()));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    // SeekBar goes 0..95, we map it to 50..1000 guests in steps of 10
    private int guestCount() {
        return 50 + binding.seekGuests.getProgress() * 10;
    }

    private long foodCostPerPlate() {
        int checkedId = binding.radioFood.getCheckedRadioButtonId();
        if (checkedId == R.id.radioNonVeg) return 1_200;
        if (checkedId == R.id.radioBuffet) return 2_000;
        return 800;
    }

    private long numberFrom(CharSequence text) {
        try {
            return Long.parseLong(text.toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void calculateBudget() {
        int guests = guestCount();

        List<ExpenseItem> items = Arrays.asList(
                new ExpenseItem("🏛️ Venue", venueCosts[binding.spinnerVenue.getSelectedItemPosition()], sliceColors[0]),
                new ExpenseItem("🍽️ Food (" + guests + " guests)", foodCostPerPlate() * guests, sliceColors[1]),
                new ExpenseItem("📷 Photography", photoCosts[binding.spinnerPhoto.getSelectedItemPosition()], sliceColors[2]),
                new ExpenseItem("🌸 Decoration", decorCosts[binding.spinnerDecor.getSelectedItemPosition()], sliceColors[3]),
                new ExpenseItem("👰 Bride Outfit", numberFrom(binding.etBride.getText()), sliceColors[4]),
                new ExpenseItem("🤵 Groom Outfit", numberFrom(binding.etGroom.getText()), sliceColors[5]),
                new ExpenseItem("💍 Jewelry", numberFrom(binding.etJewelry.getText()), sliceColors[6]),
                new ExpenseItem("🎁 Miscellaneous", numberFrom(binding.etMisc.getText()), sliceColors[7])
        );

        long total = 0;
        for (ExpenseItem item : items) total += item.amount;

        binding.rvBreakdown.setLayoutManager(new LinearLayoutManager(this));
        binding.rvBreakdown.setAdapter(new ExpenseAdapter(items, indianFormat));
        binding.pieChart.setData(items);

        binding.tvRemark.setText(remarkFor(total));
        binding.cardResult.setVisibility(View.VISIBLE);

        animateTotal(total);
        binding.confettiView.celebrate();
    }

    // Count-up animation for the total amount
    private void animateTotal(long total) {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) total);
        animator.setDuration(1200);
        animator.addUpdateListener(a -> {
            long value = (long) (float) (Float) a.getAnimatedValue();
            binding.tvTotal.setText("₹" + indianFormat.format(value));
        });
        animator.start();
    }

    private String remarkFor(long total) {
        // A decent professional certification costs about ₹15,000
        long certs = total / 15_000;
        if (total < 500_000) return "😌 Simple and elegant.";
        if (total < 1_500_000)
            return "🤦 Stupid idiot! Spend this much on certifications da — that's "
                    + indianFormat.format(certs) + " certifications!";
        if (total < 3_000_000) return "💸 Your wallet needs emotional support.";
        return "🏦 Bank manager wants to know your location.";
    }
}
