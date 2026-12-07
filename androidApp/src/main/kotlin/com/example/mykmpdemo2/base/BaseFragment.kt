package com.example.mykmpdemo2.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Fragment 基类：安全管理 ViewBinding 生命周期，并按视图生命周期观察 ViewModel。
 *
 * 子类仅在需要定制展示时重写 [showLoading] / [showError]。
 */
abstract class BaseFragment<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB,
) : Fragment() {

    private var _binding: VB? = null

    protected val binding: VB
        get() = requireNotNull(_binding) { "Binding 仅在 onCreateView 与 onDestroyView 之间有效" }

    protected open val viewModel: BaseViewModel? = null

    /** 可选通用进度条；页面可重写 showLoading 自行处理。 */
    protected open val loadingView: View? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = bindingInflater(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
        observeViewModel()
    }

    protected open fun setupViews() = Unit

    protected open fun observeData() = Unit

    protected open fun showLoading(isLoading: Boolean) {
        loadingView?.isVisible = isLoading
    }

    protected open fun showError(error: UiError) {
        Snackbar.make(binding.root, error.displayMessage(requireContext()), Snackbar.LENGTH_LONG).show()
    }

    private fun observeViewModel() {
        val vm = viewModel ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            vm.loading
                .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .collect { showLoading(it) }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            vm.error
                .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .collect { showError(it) }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
