package com.example.myitapplication;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;

@RunWith(AndroidJUnit4.class)
public class ReservationTest {
    @Test public void allDevicesOpenCorrectForm() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            int[] images = {R.id.image_computer, R.id.image_phone, R.id.image_printer};
            String[] devices = {"Računalnik", "Telefon", "Tiskalnik"};
            for (int i = 0; i < images.length; i++) {
                onView(withId(images[i])).perform(scrollTo(), click());
                onView(withId(R.id.title)).check(matches(withText("Rezervacija • " + devices[i])));
                onView(withId(R.id.back)).perform(click());
            }
        }
    }

    @Test public void formValidationAndSelection() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.image_computer)).perform(click());
            onView(withId(R.id.submit)).perform(scrollTo(), click());
            onView(withId(R.id.name)).check(matches(hasErrorText("Izpolnite obvezno polje.")));
            onView(withId(R.id.name)).perform(scrollTo(), replaceText("Ana Novak"), closeSoftKeyboard());
            onView(withId(R.id.email)).perform(scrollTo(), replaceText("ana@example.si"), closeSoftKeyboard());
            onView(withId(R.id.telephone)).perform(scrollTo(), replaceText("031555123"), closeSoftKeyboard());
            onView(withId(R.id.service)).perform(scrollTo(), click());
            onData(allOf(is(instanceOf(CharSequence.class)), is("Popravilo"))).perform(click());
            onView(withId(R.id.problem)).perform(scrollTo(), replaceText("Računalnik se izklopi."), closeSoftKeyboard());
            onView(withId(R.id.contact_email)).perform(scrollTo(), click());
            onView(withId(R.id.contact_sms)).perform(scrollTo(), click());
            onView(withId(R.id.contact_email)).check(matches(isNotChecked()));
            onView(withId(R.id.contact_sms)).check(matches(isChecked()));
            onView(withId(R.id.date)).perform(scrollTo(), click());
            onView(withClassName(endsWith("DatePicker"))).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.time)).perform(scrollTo(), click());
            onView(withClassName(endsWith("TimePicker"))).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.submit)).perform(scrollTo(), click());
            onView(withText("Potrditev zahtevka")).check(matches(isDisplayed()));
            onView(withText("PREKLIČI")).perform(click());
            onView(withId(R.id.name)).perform(scrollTo()).check(matches(withText("Ana Novak")));
            onView(withId(R.id.submit)).perform(scrollTo(), click());
            onView(withText("POTRDI")).perform(click());
            onView(withId(R.id.submit)).check(matches(isDisplayed()));
        }
    }
}

