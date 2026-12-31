package com.oibsip.todo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Paint;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import com.oibsip.todo.backend.auth.Session;
import com.oibsip.todo.backend.auth.User;
import com.oibsip.todo.backend.auth.UserRepository;
import com.oibsip.todo.backend.shared.AppDatabase;
import com.oibsip.todo.backend.tasks.TaskRepository;
import com.oibsip.todo.frontend.auth.LoginActivity;
import com.oibsip.todo.frontend.auth.SignUpActivity;
import com.oibsip.todo.frontend.profile.ProfileActivity;
import com.oibsip.todo.frontend.tasks.TaskListActivity;
import java.util.function.BooleanSupplier;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public class TodoAppTest {
    private Context context;
    private UserRepository users;

    @Before
    public void emptyDatabase() {
        context = RuntimeEnvironment.getApplication();
        AppDatabase.get(context).getWritableDatabase().delete("users", null, null);
        new Session(context).end();
        users = new UserRepository(context);
    }

    private static <T extends Activity> T open(Class<T> screen) {
        return Robolectric.buildActivity(screen).setup().get();
    }

    private static void type(Activity screen, int id, String text) {
        ((EditText) screen.findViewById(id)).setText(text);
    }

    private static Class<?> nextScreen(Activity screen) throws Exception {
        for (int i = 0; i < 200; i++) {
            ShadowLooper.idleMainLooper();
            Intent next = Shadows.shadowOf(screen).getNextStartedActivity();
            if (next != null) return Class.forName(next.getComponent().getClassName());
            Thread.sleep(25);
        }
        return null;
    }

    private static void waitUntil(BooleanSupplier condition) throws Exception {
        for (int i = 0; i < 200 && !condition.getAsBoolean(); i++) {
            Thread.sleep(25);
            ShadowLooper.idleMainLooper();
        }
        assertTrue(condition.getAsBoolean());
    }

    private static ListView list(Activity screen) {
        ShadowLooper.idleMainLooper();
        ListView list = screen.findViewById(R.id.tasks);
        list.measure(View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, 800, 1200);
        return list;
    }

    @Test
    public void signUpThenLogOut() throws Exception {
        SignUpActivity signUp = open(SignUpActivity.class);
        type(signUp, R.id.name, "Asha");
        type(signUp, R.id.email, "asha@test.dev");
        type(signUp, R.id.password, "short1");
        signUp.findViewById(R.id.register).performClick();
        assertNotNull(((EditText) signUp.findViewById(R.id.password)).getError());
        type(signUp, R.id.password, "password1");
        signUp.findViewById(R.id.register).performClick();
        assertEquals(TaskListActivity.class, nextScreen(signUp));

        TaskListActivity tasks = open(TaskListActivity.class);
        tasks.findViewById(R.id.profile).performClick();
        assertEquals(ProfileActivity.class, nextScreen(tasks));
        ProfileActivity profile = open(ProfileActivity.class);
        profile.findViewById(R.id.log_out).performClick();
        assertEquals(LoginActivity.class, nextScreen(profile));
        assertNull(new Session(context).user());
    }

    @Test
    public void profileChangesNameAndPassword() throws Exception {
        new Session(context).start(users.register("Asha", "asha@test.dev", "password1"));
        ProfileActivity profile = open(ProfileActivity.class);
        type(profile, R.id.name, "Asha Rao");
        profile.findViewById(R.id.save_name).performClick();
        TextView title = open(TaskListActivity.class).findViewById(R.id.title);
        assertTrue(title.getText().toString().startsWith("Asha Rao"));

        EditText current = profile.findViewById(R.id.current_password);
        type(profile, R.id.current_password, "wrong");
        type(profile, R.id.new_password, "password2");
        profile.findViewById(R.id.change_password).performClick();
        waitUntil(() -> current.getError() != null);
        assertNotNull(users.login("asha@test.dev", "password1"));
        type(profile, R.id.current_password, "password1");
        profile.findViewById(R.id.change_password).performClick();
        waitUntil(() -> current.length() == 0);
        assertNotNull(users.login("asha@test.dev", "password2"));
        assertNull(users.login("asha@test.dev", "password1"));
    }

    @Test
    public void loginChecksPassword() throws Exception {
        users.register("Asha", "asha@test.dev", "password1");
        LoginActivity login = open(LoginActivity.class);
        type(login, R.id.email, "ASHA@test.dev");
        type(login, R.id.password, "wrong");
        login.findViewById(R.id.log_in).performClick();
        assertNull(nextScreen(login));
        assertEquals("Email or password is incorrect", ShadowToast.getTextOfLatestToast());
        type(login, R.id.password, "password1");
        login.findViewById(R.id.log_in).performClick();
        assertEquals(TaskListActivity.class, nextScreen(login));
    }

    @Test
    public void passwordIsHashedAndEmailIsUnique() {
        assertNotNull(users.register("Asha", "asha@test.dev", "password1"));
        assertNull(users.register("Other", "Asha@Test.dev", "password2"));
        try (Cursor row = AppDatabase.get(context).getReadableDatabase()
                .rawQuery("SELECT password_hash FROM users", null)) {
            row.moveToFirst();
            assertFalse(row.getString(0).contains("password1"));
        }
    }

    @Test
    public void addCompleteAndDelete() {
        new Session(context).start(users.register("Asha", "asha@test.dev", "password1"));
        TaskListActivity screen = open(TaskListActivity.class);
        assertEquals(View.VISIBLE, screen.findViewById(R.id.empty).getVisibility());

        screen.findViewById(R.id.add_task).performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        assertTrue(dialog.isShowing());
        ((EditText) dialog.findViewById(R.id.task_name)).setText("Buy milk");
        ((EditText) dialog.findViewById(R.id.task_notes)).setText("Two litres");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        assertFalse(dialog.isShowing());

        ListView list = list(screen);
        assertEquals(1, list.getCount());
        ((CheckBox) list.getChildAt(0).findViewById(R.id.done)).performClick();
        TextView name = list(screen).getChildAt(0).findViewById(R.id.name);
        assertTrue((name.getPaintFlags() & Paint.STRIKE_THRU_TEXT_FLAG) != 0);

        list(screen).getChildAt(0).findViewById(R.id.delete).performClick();
        ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        assertEquals(0, list(screen).getCount());
        assertEquals(View.VISIBLE, screen.findViewById(R.id.empty).getVisibility());
    }

    @Test
    public void tasksBelongToOneUser() {
        User asha = users.register("Asha", "asha@test.dev", "password1");
        User ravi = users.register("Ravi", "ravi@test.dev", "password1");
        TaskRepository ashaTasks = new TaskRepository(context, asha.id);
        TaskRepository raviTasks = new TaskRepository(context, ravi.id);
        ashaTasks.add("Private", "");
        assertTrue(raviTasks.findAll().isEmpty());
        raviTasks.delete(ashaTasks.findAll().get(0).id);
        assertEquals(1, ashaTasks.findAll().size());
    }

    @Test
    public void taskListNeedsLogin() throws Exception {
        assertEquals(LoginActivity.class, nextScreen(open(TaskListActivity.class)));
    }
}
