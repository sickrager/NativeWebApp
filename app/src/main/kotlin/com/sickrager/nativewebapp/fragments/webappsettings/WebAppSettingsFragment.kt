package com.sickrager.nativewebapp.fragments.webappsettings

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Html
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.ShortcutDialogFragment
import com.sickrager.nativewebapp.databinding.WebappSettingsBinding
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.model.WebApp
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.DateUtils.convertStringToCalendar
import com.sickrager.nativewebapp.util.DateUtils.getHourMinFormat
import com.sickrager.nativewebapp.helper.BiometricPromptHelper
import com.sickrager.nativewebapp.util.UserAgentPreset
import com.sickrager.nativewebapp.util.UserAgentPresetStore
import com.sickrager.nativewebapp.util.Utility
import com.sickrager.nativewebapp.util.ProcessUtils.closeAllWebAppsAndProcesses
import java.util.Calendar

/**
 * Settings screen for a single web app, extracted from WebAppSettingsActivity
 * (two-pane stage 1, refs #260). The logic is unchanged; hosting moved to the
 * activity so the same screen can later be embedded as the detail pane of a
 * two-pane layout on large screens. The host activity keeps the historical
 * intent contract (INTENT_WEBAPPID extra).
 */
class WebAppSettingsFragment : Fragment() {

    interface Host {
        fun updateToolbarTitle(title: String)
        fun finishAndRelaunchMain()
        fun finishHost()
    }

    private var _binding: WebappSettingsBinding? = null
    private val binding get() = _binding!!

    private var webappID: Int = -1
    private var webapp: WebApp? = null
    private var isGlobalWebApp: Boolean = false

    private val host: Host? get() = activity as? Host

    companion object {
        fun newInstance(webappID: Int) = WebAppSettingsFragment().apply {
            arguments = bundleOf(Const.INTENT_WEBAPPID to webappID)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = WebappSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        host?.updateToolbarTitle(getString(R.string.web_app_settings))

        webappID = requireArguments().getInt(Const.INTENT_WEBAPPID, -1)
        Utility.Assert(webappID != -1, "WebApp ID could not be retrieved.")
        isGlobalWebApp = webappID == DataManager.getInstance().settings.globalWebApp.ID

        if (isGlobalWebApp) {
            webapp = DataManager.getInstance().settings.globalWebApp
            prepareGlobalWebAppScreen()
        } else webapp = DataManager.getInstance().getWebAppIgnoringGlobalOverride(webappID, true)

        if (webapp == null) {
            host?.finishHost()
            return
        }
        val modifiedWebapp = WebApp(webapp!!)
        binding.webapp = modifiedWebapp

        setupSaveAndCancel(modifiedWebapp)
        setupDarkModeElements()
        setupDesktopUserAgentHint()
        setupUserAgentPresets()
        setupShortcutButton()
        setupSwitchListeners(webapp!!)
        setupBiometricSwitch(modifiedWebapp)
        setupIsolatedProfileSwitch(modifiedWebapp)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * The biometric access switch must not use two-way data binding: the new value may only
     * be applied after a successful BiometricPrompt authentication. Toggling is therefore
     * reverted immediately and only re-applied in the prompt success callback, with the change
     * listener detached while the checked state is set programmatically (fixes #1).
     */
    private fun setupBiometricSwitch(modifiedWebapp: WebApp) {
        val switchBiometricAccess = binding.switchBiometricAccess
        val listener = BiometricSwitchListener(this, switchBiometricAccess, modifiedWebapp)

        switchBiometricAccess.setOnCheckedChangeListener(null)
        switchBiometricAccess.isChecked = modifiedWebapp.isBiometricProtection
        switchBiometricAccess.setOnCheckedChangeListener(listener)
    }

    private fun setupIsolatedProfileSwitch(modifiedWebapp: WebApp) {
        val switch = binding.switchIsolatedProfile
        val hint = binding.textIsolatedProfileHint
        switch.visibility = View.VISIBLE
        hint.visibility = View.VISIBLE
        if (isGlobalWebApp) {
            switch.setText(R.string.sandbox_global_default)
            hint.setText(R.string.sandbox_global_default_hint)
        } else {
            switch.setText(R.string.sandbox_app)
            hint.setText(R.string.sandbox_app_hint)
        }
        switch.setOnCheckedChangeListener(null)
        switch.isChecked = modifiedWebapp.isUseIsolatedProfile
        switch.setOnCheckedChangeListener(
            IsolatedProfileSwitchListener(this, switch, modifiedWebapp, isGlobalWebApp)
        )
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
                requireActivity().getSystemService(Activity.ACTIVITY_SERVICE) as ActivityManager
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
                DataManager.getInstance().replaceWebApp(modifiedWebapp)
            }

            host?.finishAndRelaunchMain()
        }

        binding.btnCancel.setOnClickListener { host?.finishHost() }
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
     * Offers a selection of current browser user agent strings for the custom
     * user agent field. Entries are grouped by browser and platform (refs
     * #140) and are refreshed from whatismybrowser.com once per day; the
     * bundled resource arrays serve as the initial and fallback source.
     * Selecting an entry writes it into the text field; the trailing
     * "Custom" entry clears the field for manual input. The initial
     * selection event fired while attaching the listener is ignored so the
     * stored user agent is not overwritten.
     */
    private fun setupUserAgentPresets() {
        val spinner = binding.spinnerUserAgentPresets
        var selectionFromUser = false
        val adapter = UserAgentPresetAdapter(UserAgentPresetStore.loadPresets(requireActivity()))
        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!selectionFromUser) return
                val preset = adapter.presetAt(position)
                if (preset.value.isEmpty())
                    binding.textUserAgent.setText("")
                else
                    binding.textUserAgent.setText(preset.value)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spinner.setOnTouchListener { _, _ ->
            selectionFromUser = true
            false
        }
        UserAgentPresetStore.refreshIfStale(requireActivity()) { refreshed ->
            if (isAdded) adapter.update(refreshed)
        }
    }

    /**
     * Two-line spinner adapter for user agent presets: browser and version on
     * the first line, platform on the second line. A trailing "Custom" entry
     * (empty value) allows manual input.
     */
    private inner class UserAgentPresetAdapter(presets: List<UserAgentPreset>) : BaseAdapter() {
        private var entries: List<UserAgentPreset> = presets + customEntry()

        private fun customEntry(): UserAgentPreset =
            UserAgentPreset(getString(R.string.user_agent_preset_custom), "", "")

        fun presetAt(position: Int): UserAgentPreset = entries[position]

        fun update(presets: List<UserAgentPreset>) {
            entries = presets + customEntry()
            notifyDataSetChanged()
        }

        override fun getCount(): Int = entries.size

        override fun getItem(position: Int): Any = entries[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
            bindView(position, convertView, parent, R.layout.item_user_agent_preset, false)

        override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
            bindView(position, convertView, parent, R.layout.item_user_agent_preset_dropdown, true)

        private fun bindView(position: Int, convertView: View?, parent: ViewGroup, layout: Int, withPlatform: Boolean): View {
            val view = convertView ?: layoutInflater.inflate(layout, parent, false)
            val preset = entries[position]
            view.findViewById<TextView>(R.id.textPresetTitle).text = preset.label
            if (withPlatform)
                view.findViewById<TextView>(R.id.textPresetPlatform).text = preset.platform
            return view
        }
    }

    private fun setupShortcutButton() {
        binding.btnRecreateShortcut.setOnClickListener {
            val frag = ShortcutDialogFragment.newInstance(webapp!!)
            frag.show(childFragmentManager, "SCFetcher-" + webapp!!.ID)
        }
    }
    private fun showTimePicker(txtField: EditText) {
        val c = convertStringToCalendar(txtField.text.toString())
        val timePickerDialog = TimePickerDialog(
            requireActivity(), R.style.AppTheme,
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
        binding.labelTitle.visibility = View.GONE
        binding.labelEditableBaseUrl.visibility = View.GONE
        binding.textBaseUrl.visibility = View.GONE

        binding.globalSettingsInfoText.visibility = View.VISIBLE

        host?.updateToolbarTitle(getString(R.string.global_web_app_settings))
    }
}

/**
 * Applies per-app isolation or the new-app default only after confirmation. The switch is
 * immediately restored to the persisted candidate state and changes only the modified copy;
 * the existing Save button remains responsible for persistence and task closing.
 */
private class IsolatedProfileSwitchListener(
    private val fragment: WebAppSettingsFragment,
    private val switchIsolatedProfile: CompoundButton,
    private val webapp: WebApp,
    private val isGlobalWebApp: Boolean
) : CompoundButton.OnCheckedChangeListener {

    override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
        applySilently(webapp.isUseIsolatedProfile)
        val title = if (isGlobalWebApp) R.string.sandbox_global_default else R.string.sandbox_app
        val message = when {
            isGlobalWebApp && isChecked -> R.string.sandbox_global_confirm_enable
            isGlobalWebApp -> R.string.sandbox_global_confirm_disable
            isChecked -> R.string.sandbox_app_confirm_enable
            else -> R.string.sandbox_app_confirm_disable
        }
        AlertDialog.Builder(fragment.requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.ok) { _, _ ->
                webapp.isUseIsolatedProfile = isChecked
                applySilently(isChecked)
            }
            .setNegativeButton(R.string.cancel) { _, _ -> applySilently(webapp.isUseIsolatedProfile) }
            .setOnCancelListener { applySilently(webapp.isUseIsolatedProfile) }
            .show()
    }

    private fun applySilently(value: Boolean) {
        switchIsolatedProfile.setOnCheckedChangeListener(null)
        switchIsolatedProfile.isChecked = value
        switchIsolatedProfile.setOnCheckedChangeListener(this)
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
    private val fragment: WebAppSettingsFragment,
    private val switchBiometricAccess: CompoundButton,
    private val webapp: WebApp
) : CompoundButton.OnCheckedChangeListener {

    override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
        // Revert immediately; the new value is applied only after successful authentication.
        applySilently(!isChecked)

        val promptTitle = fragment.getString(
            if (isChecked) R.string.bioprompt_enable_restriction
            else R.string.bioprompt_disable_restricition
        )
        BiometricPromptHelper(fragment.requireActivity()).showPrompt(
            {
                if (!fragment.isAdded) return@showPrompt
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
