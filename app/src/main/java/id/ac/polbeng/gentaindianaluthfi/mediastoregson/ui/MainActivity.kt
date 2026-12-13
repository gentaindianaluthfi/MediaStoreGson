package id.ac.polbeng.gentaindianaluthfi.mediastoregson.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import id.ac.polbeng.gentaindianaluthfi.mediastoregson.data.User
import id.ac.polbeng.gentaindianaluthfi.mediastoregson.data.UserRepository
import id.ac.polbeng.gentaindianaluthfi.mediastoregson.databinding.ActivityMainBinding
import id.ac.polbeng.gentaindianaluthfi.mediastoregson.helper.Config
import id.ac.polbeng.gentaindianaluthfi.mediastoregson.viewmodel.UserViewModel
import id.ac.polbeng.gentaindianaluthfi.mediastoregson.viewmodel.UserViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: UserViewModel by viewModels {
        UserViewModelFactory(UserRepository(applicationContext))
    }

    private lateinit var userAdapter: UserAdapter

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.exportToUri(uri)
                Toast.makeText(this, "Data exported successfully", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val importLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.importFromUri(uri)
                Toast.makeText(this, "Data imported successfully", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        viewModel.loadUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(
            onEdit = { user ->
                binding.etId.setText(user.id)
                binding.etName.setText(user.name)
                binding.etEmail.setText(user.email)
            },
            onDelete = { user ->
                viewModel.deleteUser(user)
                Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show()
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = userAdapter
        }
    }

    private fun setupListeners() {
        binding.btnAdd.setOnClickListener {
            val id = binding.etId.text.toString().trim()
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Name and Email cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = if (id.isEmpty()) {
                User(name = name, email = email)
            } else {
                User(id = id, name = name, email = email)
            }

            viewModel.addOrUpdate(user)
            clearForm()
            Toast.makeText(this, "User saved", Toast.LENGTH_SHORT).show()
        }

        binding.btnExport.setOnClickListener {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = Config.MIME_TYPE
                putExtra(Intent.EXTRA_TITLE, Config.FILE_NAME)
            }
            exportLauncher.launch(intent)
        }

        binding.btnImport.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = Config.MIME_TYPE
            }
            importLauncher.launch(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.users.observe(this) { users ->
            userAdapter.submitList(users)
        }
    }

    private fun clearForm() {
        binding.etId.setText("")
        binding.etName.setText("")
        binding.etEmail.setText("")
    }
}
