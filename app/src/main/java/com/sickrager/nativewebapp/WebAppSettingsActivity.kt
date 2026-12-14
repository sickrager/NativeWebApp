package com.sickrager.nativewebapp

import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.text.Html
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.TimePicker
import com.sickrager.nativewebapp.activities.ToolbarBaseActivity
import com.sickrager.nativewebapp.databinding.WebappSettingsBinding
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DateUtils.convertStringToCalendar
import com.sickrager.nativewebapp.util.DateUtils.getHourMinFormat
import com.sickrager.nativewebapp.util.ProcessUtils.closeAllWebAppsAndProcesses
import com.sickrager.nativewebapp.helper.BiometricPromptHelper
import com.sickrager.nativewebapp.util.Utility
import java.util.Calendar

class WebAppSettingsActivity : ToolbarBaseActivity<WebappSettingsBinding>() {
    var webappID: Int = -1
    var webapp: WebApp? = null
    private var isGlobalWebApp: Boolean = false

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setToolbarTitle(getString(R.string.web_app_settings))

        webappID = intent.getIntExtra(Const.INTENT_WEBAPPID, -1)
        Utility.Assert(webappID != -1, "WebApp ID could not be retrieved.")
        isGlobalWebApp = webappID == DataManager.getInstance().settings.globalWebApp.ID

        if (isGlobalWebApp) {
            webapp = DataManager.getInstance().settings.globalWebApp
            prepareGlobalWebAppScreen()
        } else webapp = DataManager.getInstance().getWebAppIgnoringGlobalOverride(webappID, true)

        if (webapp == null) {
            finish()
            return
        }
        val modifiedWebapp = WebApp(webapp!!)
        binding.webapp = modifiedWebapp
        binding.activity = this@WebAppSettingsActivity

        setupSaveAndCancel(modifiedWebapp)
        setupDarkModeElements()
        setupPlusSettings()
        setupDesktopUserAgentHint()
        setupUserAgentPresets()
        setupShortcutButton()
        setupSwitchListeners(webapp!!)
        setupBiometricSwitch(modifiedWebapp)

    }


    /**
     * The biometric access switch must not use two-way data binding: the new value may only
     * be applied after a successful BiometricPrompt authentication. Toggling is therefore
     * reverted immediately and only re-applied in the prompt success callback, with the
     * listener detached while the checked state is set programmatically (fixes #1).
     */
    private fun setupBiometricSwitch(modifiedWebapp: WebApp) {
        val switchBiometricAccess = binding.switchBiometricAccess
        val listener = BiometricSwitchListener(this, switchBiometricAccess, modifiedWebapp)

        switchBiometricAccess.setOnCheckedChangeListener(null)
        switchBiometricAccess.isChecked = modifiedWebapp.isBiometricProtection
        switchBiometricAccess.setOnCheckedChangeListener(listener)
    }
    override fun inflateBinding(layoutInflater: LayoutInflater): WebappSettingsBinding {
        return WebappSettingsBinding.inflate(layoutInflater)
    }

    private fun setupSwitchListeners(webapp: WebApp) {
        webapp.onSwitchExpertSettingsChanged(
            binding.switchExpertSettings,
            webapp.isShowExpertSettings
        )
        webapp.onSwitchOverrideGlobalSettingsChanged(
            binding.switchOverrideGlobal,
            webapp.isOverrideGlobalSettings
        )
    }
    
    private fun setupSaveAndCancel(modifiedWebapp: WebApp) {
        binding.btnSave.setOnClickListener {
            val activityManager =
                getSystemService(ACTIVITY_SERVICE) as ActivityManager
            // Global web app => close all webview activities, save to global settings
            if (isGlobalWebApp) {
                closeAllWebAppsAndProcesses(
                    activityManager
                )
                DataManager.getInstance().settings.globalWebApp = modifiedWebapp
                DataManager.getInstance().saveGlobalSettings()
            } else {
                for (task in activityManager.appTasks) {
                    val baseIntent = task.taskInfo?.baseIntent ?: continue
                    val id = baseIntent.getIntExtra(
                        Const.INTENT_WEBAPPID,
                        -1
                    )
                    if (id == webappID) task.finishAndRemoveTask()
                }
                activityManager.runningAppProcesses?.forEach { processInfo ->
                    if (processInfo.processName.contains("web_sandbox_" + modifiedWebapp.containerId)) {
                        Process.killProcess(processInfo.pid)
                    }
                }
                DataManager.getInstance().replaceWebApp(modifiedWebapp)
            }

            val i = Intent(this@WebAppSettingsActivity, MainActivity::class.java)
            i.putExtra(Const.INTENT_WEBAPP_CHANGED, true)
            finish()
            startActivity(i)
        }

        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun setupDarkModeElements() {
        val txtBeginDarkMode = binding.textDarkModeBegin
        val txtEndDarkMode = binding.textDarkModeEnd

        txtBeginDarkMode.setOnClickListener {
            showTimePicker(
                txtBeginDarkMode
            )
        }
        txtEndDarkMode.setOnClickListener {
            showTimePicker(
                txtEndDarkMode
            )
        }

    }

    private fun setupDesktopUserAgentHint() {
        val txt = binding.txthintUserAgent
        txt.text = Html.fromHtml(getString(R.string.hint_user_agent), Html.FROM_HTML_MODE_LEGACY)
        txt.movementMethod = LinkMovementMethod.getInstance()
    }

    /**
     * Offers a selection of current browser user agent strings (sourced from
     * whatismybrowser.com) for the custom user agent field. Selecting an entry
     * writes it into the text field; the two-way data binding then applies it
     * to the web app. The initial selection event fired while attaching the
     * listener is ignored so the stored user agent is not overwritten.
     */
    private fun setupUserAgentPresets() {
        val labels = resources.getStringArray(R.array.user_agent_preset_labels)
        val values = resources.getStringArray(R.array.user_agent_preset_values)
        val spinner = binding.spinnerUserAgentPresets
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        var selectionFromUser = false
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!selectionFromUser) return
                binding.textUserAgent.setText(values[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spinner.setOnTouchListener { _, _ ->
            selectionFromUser = true
            false
        }
    }

    private fun setupShortcutButton() {
        binding.btnRecreateShortcut.setOnClickListener {
            val frag = ShortcutDialogFragment.newInstance(webapp!!)
            frag.show(supportFragmentManager, "SCFetcher-" + webapp!!.ID)
        }
    }

    private fun setupPlusSettings() {
        if (!BuildConfig.FLAVOR.contains("extended")) {
            binding.sectionDarkmode.visibility = View.GONE
            binding.sectionSandbox.visibility = View.GONE
            binding.sectionKioskMode.visibility = View.GONE
            binding.sectionAccessRestriction.visibility = View.GONE
        }
    }

    private fun showTimePicker(txtField: EditText) {
        val c = convertStringToCalendar(txtField.text.toString())
        val timePickerDialog = TimePickerDialog(
            this@WebAppSettingsActivity, R.style.AppTheme,
            { timePicker: TimePicker?, selectedHour: Int, selectedMinute: Int ->
                val datetime = Calendar.getInstance()
                datetime[Calendar.HOUR_OF_DAY] = selectedHour
                datetime[Calendar.MINUTE] = selectedMinute
                txtField.setText(getHourMinFormat().format(datetime.time))
            }, c!![Calendar.HOUR_OF_DAY], c[Calendar.MINUTE], true
        )
        timePickerDialog.show()
    }

    private fun prepareGlobalWebAppScreen() {
        binding.btnRecreateShortcut.visibility = View.GONE
        binding.labelWebAppName.visibility = View.GONE
        binding.txtWebAppName.visibility = View.GONE
        binding.switchOverrideGlobal.visibility = View.GONE
        binding.sectionSSL.visibility = View.GONE
        binding.sectionSandbox.visibility = View.GONE
        binding.labelTitle.visibility = View.GONE
        binding.labelEditableBaseUrl.visibility = View.GONE
        binding.textBaseUrl.visibility = View.GONE

        binding.globalSettingsInfoText.visibility = View.VISIBLE

        setToolbarTitle(getString(R.string.global_web_app_settings))
    }
}

/**
 * Handles the biometric access restriction switch. The switch must not use two-way data
 * binding: the new value may only be applied after a successful BiometricPrompt
 * authentication. The toggle is therefore reverted immediately and only re-applied in
 * the prompt success callback, with the change listener detached while setting the
 * checked state programmatically (fixes #1).
 */
private class BiometricSwitchListener(
    private val activity: WebAppSettingsActivity,
    private val switchBiometricAccess: CompoundButton,
    private val webapp: WebApp
) : CompoundButton.OnCheckedChangeListener {

    override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
        // Revert immediately; the new value is applied only after successful authentication.
        applySilently(!isChecked)

        val promptTitle = activity.getString(
            if (isChecked) R.string.bioprompt_enable_restriction
            else R.string.bioprompt_disable_restricition
        )
        BiometricPromptHelper(activity).showPrompt(
            {
                if (activity.isFinishing || activity.isDestroyed) return@showPrompt
                webapp.isBiometricProtection = isChecked
                applySilently(isChecked)
            },
            {},
            promptTitle
        )
    }

    private fun applySilently(value: Boolean) {
        switchBiometricAccess.setOnCheckedChangeListener(null)
        switchBiometricAccess.isChecked = value
        switchBiometricAccess.setOnCheckedChangeListener(this)
    }
}
