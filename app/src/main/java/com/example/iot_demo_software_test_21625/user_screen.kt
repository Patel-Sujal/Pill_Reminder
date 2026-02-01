package com.example.iot_demo_software_test_21625

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import coil.load
import com.example.iot_demo_software_test_21625.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class user_screen : Fragment() {

    private lateinit var profileImage: ImageView
    private lateinit var cameraIcon: ImageView
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_user_screen, container, false)

        profileImage = view.findViewById(R.id.profileImage)
        cameraIcon = view.findViewById(R.id.cameraIcon)
        progressBar = view.findViewById(R.id.uploadProgress)

        val prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE)
        val name = prefs.getString("name", "") ?: ""
        val email = prefs.getString("email", "") ?: ""
        val phone = prefs.getString("phone", "") ?: ""
        val dob = prefs.getString("dob", "") ?: ""
        val imageUrl = prefs.getString("image", "") ?: ""

        if (imageUrl.isNotEmpty()) {
            profileImage.load("http://192.168.43.50:3000$imageUrl")
        } else {
            profileImage.setImageResource(R.drawable.ic_launcher_background)
        }

        val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                uploadProfileImageToServer(it, prefs.getString("token", "") ?: "")
            }
        }

        cameraIcon.setOnClickListener {
            pickImage.launch("image/*")
        }

        view.findViewById<TextView>(R.id.tvName)?.text = name
        view.findViewById<TextView>(R.id.tvEmail)?.text = email
        view.findViewById<TextView>(R.id.profileName)?.text = name
        view.findViewById<TextView>(R.id.profileEmail)?.text = email
        view.findViewById<TextView>(R.id.profilePhone)?.text = phone
        view.findViewById<TextView>(R.id.profileDob)?.text = dob

        view.findViewById<View>(R.id.logoutLayout)?.setOnClickListener {
            prefs.edit().clear().apply()

            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }


        return view
    }

    private fun uploadProfileImageToServer(uri: Uri, token: String) {
        cameraIcon.visibility = View.GONE
        progressBar.visibility = View.VISIBLE

        val file = File(requireContext().cacheDir, "upload.jpg").apply {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            this.outputStream().use { inputStream?.copyTo(it) }
        }

        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        val multipartBody = MultipartBody.Part.createFormData("image", file.name, requestFile)

        RetrofitClient.instance.uploadProfileImage("Bearer $token", multipartBody)
            .enqueue(object : Callback<Map<String, String>> {
                override fun onResponse(
                    call: Call<Map<String, String>>,
                    response: Response<Map<String, String>>
                ) {
                    progressBar.visibility = View.GONE
                    cameraIcon.visibility = View.VISIBLE

                    if (response.isSuccessful && response.body() != null) {
                        val imagePath = response.body()!!["imagePath"]
                        val prefs = requireActivity().getSharedPreferences("auth", Context.MODE_PRIVATE)
                        prefs.edit().putString("image", imagePath).apply()
                        profileImage.load("http://192.168.43.50:3000$imagePath")

                    } else {
                        Toast.makeText(requireContext(), "Upload failed", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    cameraIcon.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
