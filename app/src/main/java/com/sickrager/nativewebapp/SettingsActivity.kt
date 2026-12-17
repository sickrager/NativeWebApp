package com.sickrager.nativewebapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.sickrager.nativewebapp.util.LanguageUtils
import androidx.databinding.DataBindingUtil
import com.sickrager.nativewebapp.activities.AdblockConfigActivity
import com.sickrager.nativewebapp.activities.ToolbarBaseActivity
import com.sickrager.nativewebapp.backup.BackupManager
import com.sickrager.nativewebapp.backup.WrongBackupPasswordException
import com.sickrager.nativewebapp.databinding.GlobalSettingsBinding
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.GlobalSettings
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DiagnosticLog
import com.sickrager.nativewebapp.util.NotificationUtils
import com.sickrager.nativewebapp.util.Utility
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsActivity : ToolbarBaseActivity<GlobalSettingsBinding>() {

    /** Password for the pending full-backup export/import, set in the dialog (refs #273). */
    private var pendingBackupPassword: CharArray? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setToolbarTitle(getString(R.string.global_settings))

        val settings = DataManager.getInstance().settings
        val modified_settings = settings.copy()
        binding.settings = modified_settings
        binding.btnAdblockConfig.setOnClickListener { v: View? ->
            val intent = Intent(
                this@SettingsActivity,
                AdblockConfigActivity::class.java
            )
            intent.setAction(Intent.ACTION_VIEW)
            startActivity(intent)
        }

        binding.btnGlobalWebApp.setOnClickListener { v: View? ->
            val intent = Intent(
                this@SettingsActivity,
                WebAppSettingsActivity::class.java
            )
            intent.putExtra(
                Const.INTENT_WEBAPPID,
                settings.globalWebApp.ID
            )
            intent.setAction(Intent.ACTION_VIEW)
            startActivity(intent)
        }


        binding.btnAppLanguage.setOnClickListener { v: View? ->
            showLanguagePicker()
        }

        binding.btnExportSettings.setOnClickListener { v: View? ->
            val intent =
                Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("*/*")
            val sdf =
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            val currentDateTime = sdf.format(Date())
            intent.putExtra(Intent.EXTRA_TITLE, "NativeWebApp_$currentDateTime")
            try {
                startActivityForResult(intent, Const.CODE_WRITE_FILE)
            } catch (e: ActivityNotFoundException) {
                NotificationUtils.showInfoSnackbar(
                    this@SettingsActivity,
                    getString(R.string.no_filemanager),
                    Snackbar.LENGTH_LONG
                )
                e.printStackTrace()
            }
        }

        binding.btnImportSettings.setOnClickListener { v: View? ->
            val intent = Intent().setType("*/*").setAction(Intent.ACTION_GET_CONTENT)
            try {
                startActivityForResult(
                    Intent.createChooser(intent, "Select a file"),
                    Const.CODE_OPEN_FILE
                )
            } catch (e: ActivityNotFoundException) {
                NotificationUtils.showInfoSnackbar(
                    this@SettingsActivity,
                    getString(R.string.no_filemanager),
                    Snackbar.LENGTH_LONG
                )
                e.printStackTrace()
            }
        }

        binding.btnExportBackup.setOnClickListener { v: View? ->
            showBackupPasswordDialog(confirmPassword = true) { password ->
                pendingBackupPassword = password
                val intent =
                    Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("*/*")
                val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                intent.putExtra(Intent.EXTRA_TITLE, "NativeWebApp_FullBackup_" + sdf.format(Date()))
                try {
                    startActivityForResult(intent, Const.CODE_WRITE_BACKUP)
                } catch (e: ActivityNotFoundException) {
                    pendingBackupPassword = null
                    NotificationUtils.showInfoSnackbar(
                        this@SettingsActivity,
                        getString(R.string.no_filemanager),
                        Snackbar.LENGTH_LONG
                    )
                    e.printStackTrace()
                }
            }
        }

        binding.btnImportBackup.setOnClickListener { v: View? ->
            showBackupPasswordDialog(confirmPassword = false) { password ->
                pendingBackupPassword = password
                val intent = Intent().setType("*/*").setAction(Intent.ACTION_GET_CONTENT)
                try {
                    startActivityForResult(
                        Intent.createChooser(intent, "Select a file"),
                        Const.CODE_OPEN_BACKUP
                    )
                } catch (e: ActivityNotFoundException) {
                    pendingBackupPassword = null
                    NotificationUtils.showInfoSnackbar(
                        this@SettingsActivity,
                        getString(R.string.no_filemanager),
                        Snackbar.LENGTH_LONG
                    )
                    e.printStackTrace()
                }
            }
        }

        binding.btnSave.setOnClickListener {
            DataManager.getInstance().settings = modified_settings
            finish()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    /**
     * Password dialog for the encrypted full backup (refs #273). For the
     * export the password must be entered twice; the minimum length is
     * checked so that weak passwords are not silently accepted.
     */
    private fun showBackupPasswordDialog(confirmPassword: Boolean, onOk: (CharArray) -> Unit) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        val padding = (16 * resources.displayMetrics.density).toInt()
        layout.setPadding(padding, padding, padding, 0)

        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        input.hint = getString(R.string.backup_password)
        layout.addView(input)

        val confirm = EditText(this)
        if (confirmPassword) {
            confirm.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            confirm.hint = getString(R.string.backup_password_confirm)
            layout.addView(confirm)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.backup_password)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val password = input.text.toString()
                when {
                    password.length < MIN_BACKUP_PASSWORD_LENGTH ->
                        NotificationUtils.showInfoSnackbar(
                            this,
                            getString(R.string.backup_password_too_short),
                            Snackbar.LENGTH_LONG
                        )
                    confirmPassword && password != confirm.text.toString() ->
                        NotificationUtils.showInfoSnackbar(
                            this,
                            getString(R.string.backup_password_mismatch),
                            Snackbar.LENGTH_LONG
                        )
                    else -> onOk(password.toCharArray())
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /**
     * In-app UI language switch via per-app locales (refs #223).
     * Applies immediately via AppCompatDelegate; activities are recreated by the framework.
     * "System default" clears the app locales so the system locale is used again.
     */
    private fun showLanguagePicker() {
        val tags = LanguageUtils.SUPPORTED_LANGUAGE_TAGS
        val current = AppCompatDelegate.getApplicationLocales()
        val currentLocale = if (current.isEmpty) null else current.get(0)

        val labels = ArrayList<String>(tags.size + 1)
        labels.add(getString(R.string.app_language_system))
        var checkedItem = 0
        for (tag in tags) {
            labels.add(LanguageUtils.displayName(tag))
            if (currentLocale != null && currentLocale == java.util.Locale.forLanguageTag(tag)) {
                checkedItem = labels.size - 1
            }
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.app_language)
            .setSingleChoiceItems(labels.toTypedArray(), checkedItem) { dialog, which ->
                if (which == 0) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                } else {
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(tags[which - 1])
                    )
                }
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun inflateBinding(layoutInflater: LayoutInflater): GlobalSettingsBinding {
        return GlobalSettingsBinding.inflate(layoutInflater)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Const.CODE_WRITE_FILE && resultCode == RESULT_OK) {
            val uri = data?.data

            DataManager.getInstance()
                .saveGlobalSettings() //Needed to write legacy settings to new XML

            if (!DataManager.getInstance().saveSharedPreferencesToFile(uri)) {
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.export_failed),
                    Snackbar.LENGTH_LONG
                )
            } else {
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.export_success),
                    Snackbar.LENGTH_SHORT
                )
            }
        }
        if (requestCode == Const.CODE_OPEN_FILE && resultCode == RESULT_OK) {
            val uri = data?.data

            if (!DataManager.getInstance().loadSharedPreferencesFromFile(uri)) {
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.import_failed),
                    Snackbar.LENGTH_LONG
                )
            } else {
                val i = Intent(this@SettingsActivity, MainActivity::class.java)

                WebStorage.getInstance().deleteAllData()
                CookieManager.getInstance().removeAllCookies(null)

                DataManager.getInstance().loadAppData()
                i.putExtra(Const.INTENT_BACKUP_RESTORED, true)
                finish()
                startActivity(i)
            }
        }
        if (requestCode == Const.CODE_WRITE_BACKUP && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val password = pendingBackupPassword ?: return
            pendingBackupPassword = null
            val ok = try {
                val encrypted = BackupManager.encryptCurrentState(password)
                val stream = contentResolver.openOutputStream(uri)
                if (stream == null) {
                    false
                } else {
                    stream.use { it.write(encrypted) }
                    true
                }
            } catch (e: Exception) {
                DiagnosticLog.i("SettingsActivity", "full backup export failed: " + e.javaClass.simpleName)
                false
            }
            if (ok) {
                DataManager.getInstance().lastBackupExportTime = System.currentTimeMillis()
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.export_success),
                    Snackbar.LENGTH_SHORT
                )
            } else {
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.export_failed),
                    Snackbar.LENGTH_LONG
                )
            }
        }
        if (requestCode == Const.CODE_OPEN_BACKUP && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val password = pendingBackupPassword ?: return
            pendingBackupPassword = null
            try {
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("cannot open backup file")
                val imported = BackupManager.importFromEncrypted(bytes, password)
                DiagnosticLog.i("SettingsActivity", "full backup import ok: " + imported + " web apps")
                val i = Intent(this@SettingsActivity, MainActivity::class.java)
                i.putExtra(Const.INTENT_BACKUP_RESTORED, true)
                finish()
                startActivity(i)
            } catch (e: WrongBackupPasswordException) {
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.backup_import_wrong_password),
                    Snackbar.LENGTH_LONG
                )
            } catch (e: Exception) {
                DiagnosticLog.i("SettingsActivity", "full backup import failed: " + e.javaClass.simpleName)
                NotificationUtils.showInfoSnackbar(
                    this,
                    getString(R.string.import_failed),
                    Snackbar.LENGTH_LONG
                )
            }
        }
    }

    companion object {
        private const val MIN_BACKUP_PASSWORD_LENGTH = 4
    }
}
