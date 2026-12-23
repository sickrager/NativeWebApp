package com.sickrager.nativewebapp.activities

import android.app.ActivityManager
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.databinding.AdblockConfigActivityBinding
import com.sickrager.nativewebapp.databinding.AddAdblockConfigDialogBinding
import com.sickrager.nativewebapp.fragments.adblocklist.AdblockListFragment
import com.sickrager.nativewebapp.helper.AdblockProviderApiHelper
import com.sickrager.nativewebapp.helper.AdblockUpdateState
import com.sickrager.nativewebapp.helper.evaluateAdblockUpdate
import com.sickrager.nativewebapp.model.AdblockConfig
import com.sickrager.nativewebapp.model.DataManager
import com.sickrager.nativewebapp.util.Const
import com.sickrager.nativewebapp.util.NotificationUtils
import com.sickrager.nativewebapp.util.ProcessUtils
import io.github.edsuns.adfilter.AdFilter


class AdblockConfigActivity : ToolbarBaseActivity<AdblockConfigActivityBinding>() {
    private lateinit var adblockListFragment: AdblockListFragment
    private var adFilter: AdFilter? = null
    private var filterUpdateInProgress = false
    private var previousFilterUpdateTimes: Map<String, Long> = emptyMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding.adblockFab.setOnClickListener { showAddAdblockDialog() }

        binding.btnRestoreDefault.setOnClickListener {
            DataManager.getInstance().apply {
                settings.globalWebApp.adBlockSettings = Const.getDefaultAdBlockConfig()
                saveGlobalSettings()
            }
            ProcessUtils.closeAllWebAppsAndProcesses(getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager)
            updateAdblockList()
        }

        binding.btnUpdateFilters.setOnClickListener { startFilterUpdate() }
        adFilter = runCatching { AdFilter.get(applicationContext) }.getOrNull()
        observeFilterUpdates()

        setToolbarTitle(getString(R.string.adblock_config))

        adblockListFragment =
            supportFragmentManager.findFragmentById(R.id.adblock_fragment_container_view) as AdblockListFragment
    }

    override fun inflateBinding(layoutInflater: LayoutInflater): AdblockConfigActivityBinding {
        return AdblockConfigActivityBinding.inflate(layoutInflater)
    }

    private fun observeFilterUpdates() {
        adFilter?.viewModel?.filters?.observe(this) { filters ->
            if (!filterUpdateInProgress) return@observe
            when (evaluateAdblockUpdate(filters?.values.orEmpty(), previousFilterUpdateTimes)) {
                AdblockUpdateState.RUNNING -> showFilterUpdateStatus(R.string.adblock_update_running, true)
                AdblockUpdateState.SUCCESS -> finishFilterUpdate(R.string.adblock_update_success)
                AdblockUpdateState.FAILED -> finishFilterUpdate(R.string.adblock_update_failed)
            }
        }
    }

    private fun startFilterUpdate() {
        val configs = DataManager.getInstance().settings.globalWebApp.adBlockSettings
        if (configs.isEmpty()) {
            showFilterUpdateStatus(R.string.adblock_update_empty, false)
            return
        }
        val currentAdFilter = adFilter
        if (currentAdFilter == null) {
            showFilterUpdateStatus(R.string.adblock_update_failed, false)
            return
        }
        val installedFilters = currentAdFilter.viewModel.filters.value?.values.orEmpty()
        previousFilterUpdateTimes = configs.associate { config ->
            val installedFilter = installedFilters.firstOrNull { it.url == config.value }
            config.value to (installedFilter?.updateTime ?: -1L)
        }
        filterUpdateInProgress = true
        showFilterUpdateStatus(R.string.adblock_update_running, true)
        val result = runCatching {
            AdblockProviderApiHelper(currentAdFilter)
                .synchronizeAdblockProviderWithSettings(configs, forceUpdate = true)
        }
        if (result.isFailure) {
            result.exceptionOrNull()?.printStackTrace()
            finishFilterUpdate(R.string.adblock_update_failed)
        }
    }

    private fun finishFilterUpdate(message: Int) {
        filterUpdateInProgress = false
        previousFilterUpdateTimes = emptyMap()
        showFilterUpdateStatus(message, false)
    }

    private fun showFilterUpdateStatus(message: Int, running: Boolean) {
        binding.adblockUpdateStatus.setText(message)
        binding.adblockUpdateStatus.visibility = View.VISIBLE
        binding.btnUpdateFilters.isEnabled = !running
    }

    private fun updateAdblockList() {
        adblockListFragment.updateAdblockList()
    }

    private fun showAddAdblockDialog() {
        val localBinding = AddAdblockConfigDialogBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(localBinding.root)
            .setTitle(getString(R.string.add_a_new_adblock_provider))
            .setPositiveButton(android.R.string.ok) { _: DialogInterface, _: Int ->

                val url = localBinding.addAdblockUrl.text.toString().trim()

                val formattedUrl =
                    if (url.startsWith("https://") || url.startsWith("http://")) url else "https://$url"

                val urlAlreadyExists = DataManager.getInstance().settings.globalWebApp.adBlockSettings.any { it.value == formattedUrl}
                if(urlAlreadyExists) {
                    NotificationUtils.showToast(this, getString(R.string.entry_already_exists))
                    return@setPositiveButton
                }

                DataManager.getInstance().apply {
                    val label =
                        if (localBinding.addAdblockLabel.text.isNotEmpty()) localBinding.addAdblockLabel.text.toString() else url
                    settings.globalWebApp.adBlockSettings += AdblockConfig(label, formattedUrl)
                    saveGlobalSettings()
                }
                updateAdblockList()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        dialog.show()

        val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        okButton.isEnabled = false
        localBinding.addAdblockUrl.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                okButton.isEnabled = !s.isNullOrBlank()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

    }
}


