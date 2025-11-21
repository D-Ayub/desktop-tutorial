package com.example.CodersHub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.CodersHub.R
import com.example.CodersHub.adapter.CourseAdapter
import com.example.CodersHub.data.AppDatabase
import com.example.CodersHub.data.DatabaseSeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private lateinit var rvPopularCourses: RecyclerView
    private lateinit var rvNewCourses: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.layout_home_content, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvPopularCourses = view.findViewById(R.id.rvPopularCourses)
        rvNewCourses = view.findViewById(R.id.rvNewCourses)

        lifecycleScope.launch {
            DatabaseSeeder.seed(requireContext())
            loadCourses()
        }
    }

    private suspend fun loadCourses() {
        val db = AppDatabase.getDatabase(requireContext())
        val dao = db.courseDao()

        val allCourses = withContext(Dispatchers.IO) {
            dao.getAllCourses()
        }

        // Горизонтальный список
        rvPopularCourses.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvPopularCourses.adapter = CourseAdapter(
            allCourses,
            requireActivity() as AppCompatActivity
        )

        // Вертикальный список
        rvNewCourses.layoutManager = LinearLayoutManager(requireContext())
        rvNewCourses.adapter = CourseAdapter(
            allCourses,
            requireActivity() as AppCompatActivity
        )
    }
}
