package com.example.lec_db_1

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lec_db_1.databinding.FragmentTasksBinding

class TasksFragment : Fragment() {

    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: TasksViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)

        val application = requireNotNull(this.activity).application
        val dao = TaskDatabase.getInstance(application).taskDao
        val viewModelFactory = TasksViewModelFactory(dao)

        viewModel = ViewModelProvider(
            this, viewModelFactory
        ).get(TasksViewModel::class.java)

        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner

        // Налаштування RecyclerView
        val adapter = TaskAdapter { task ->
            // Перехід до екрану редагування по кліку на елемент
            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.fragment_container_view,
                    EditTaskFragment.newInstance(task.taskId)
                )
                .addToBackStack(null)
                .commit()
        }

        binding.tasksRecyclerView.layoutManager =
            LinearLayoutManager(requireContext())
        binding.tasksRecyclerView.adapter = adapter

        // Спостерігаємо за списком задач
        viewModel.tasks.observe(viewLifecycleOwner) { taskList ->
            adapter.submitList(taskList)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
