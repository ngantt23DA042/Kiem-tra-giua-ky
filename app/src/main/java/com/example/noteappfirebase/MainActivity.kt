package com.example.noteappfirebase

import androidx.compose.ui.res.painterResource
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AuthApp()
            }
        }
    }
}

@Composable
fun AuthApp() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    if (currentUser == null) {
        LoginScreen(onLoginSuccess = { currentUser = auth.currentUser })
    } else {
        ProductApp(
            userEmail = currentUser?.email ?: "",
            onLogout = {
                auth.signOut()
                currentUser = null
            }
        )
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFE8F5E9) // xanh lá nhạt nhẹ nhàng
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Logo
            Image(
                painter = painterResource(id = R.drawable.tuctactea_logo),
                contentDescription = "Túc Tắc Tea Logo",
                modifier = Modifier
                    .size(110.dp)
                    .padding(bottom = 12.dp),
                contentScale = ContentScale.Fit
            )

            // Tiêu đề
            Text(
                text = "Túc Tắc Tea",
                fontSize = 28.sp,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isLogin) "Đăng nhập để thưởng trà 🍃" else "Tạo tài khoản mới 🌱",
                color = Color(0xFF4CAF50),
                fontSize = 15.sp
            )
            Spacer(Modifier.height(24.dp))

            // --- Email Field ---
            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF388E3C)) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF4CAF50)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(20.dp))
            )

            Spacer(Modifier.height(14.dp))

            // --- Password Field ---
            var passwordVisible by remember { mutableStateOf(false) }
            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Mật khẩu") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF388E3C)) },
                trailingIcon = {
                    val icon = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(icon, contentDescription = null, tint = Color(0xFF4CAF50))
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF4CAF50)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(20.dp))
            )


            Spacer(Modifier.height(22.dp))

            // --- Nút chính ---
            Button(
                onClick = {
                    loading = true
                    if (isLogin) {
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                                loading = false
                                onLoginSuccess()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show()
                                loading = false
                            }
                    } else {
                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                                loading = false
                                onLoginSuccess()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Đăng ký thất bại!", Toast.LENGTH_SHORT).show()
                                loading = false
                            }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
            ) {
                if (loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Text(if (isLogin) "Đăng nhập" else "Đăng ký", color = Color.White, fontSize = 18.sp)
                }
            }

            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { isLogin = !isLogin }) {
                Text(
                    if (isLogin) "Chưa có tài khoản? Đăng ký" else "Đã có tài khoản? Đăng nhập",
                    color = Color(0xFF2E7D32),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun ProductApp(userEmail: String, onLogout: () -> Unit) {
    val isAdmin = userEmail.contains("admin") // Email có từ "admin" thì là admin
    val database = FirebaseDatabase.getInstance().getReference("products")

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var productList by remember { mutableStateOf(listOf<Product>()) }


    // Lắng nghe dữ liệu Firebase
    LaunchedEffect(Unit) {
        database.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val temp = mutableListOf<Product>()
                for (item in snapshot.children) {
                    val p = item.getValue(Product::class.java)
                    if (p != null) temp.add(p)
                }
                productList = temp
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Xin chào ${if (isAdmin) "Admin" else "User"}", fontWeight = FontWeight.Bold)
        Text(userEmail, color = Color.Gray, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))

        if (isAdmin) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên sản phẩm") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Loại sản phẩm") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Giá sản phẩm") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))

            OutlinedButton(
                onClick = { fileName = "pexels-blaque-x-264516-863963.jpg" },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Folder, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(fileName.ifEmpty { "Chọn file ảnh" })
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val id = database.push().key ?: ""
                    val imageUrl = "https://www.tuctactea.com.vn/wp-content/uploads/2024/06/tra-sua-hong-kong-PMT.png"
                    val newProduct = Product(id, name, category, price, imageUrl)
                    database.child(id).setValue(newProduct)
                    name = ""
                    category = ""
                    price = ""
                    fileName = ""
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
            ) {
                Text("THÊM SẢN PHẨM", color = Color.White)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Danh sách sản phẩm:", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(productList) { product ->
                ProductItem(
                    product = product,
                    onDelete = { id -> if (isAdmin) database.child(id).removeValue() },
                    onEdit = { updated ->
                        if (isAdmin) database.child(updated.id!!).setValue(updated)
                    },
                    isAdmin = isAdmin
                )
            }
        }

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Đăng xuất", color = Color.White)
        }
    }
}

@Composable
fun ProductItem(product: Product, onDelete: (String) -> Unit, onEdit: (Product) -> Unit, isAdmin: Boolean) {
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        var name by remember { mutableStateOf(product.name) }
        var category by remember { mutableStateOf(product.category) }
        var price by remember { mutableStateOf(product.price) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Sửa sản phẩm") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên sản phẩm") })
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Loại sản phẩm") })
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Giá sản phẩm") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onEdit(product.copy(name = name, category = category, price = price))
                    showEditDialog = false
                }) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, Color(0xFFBBDEFB), RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(product.imageUrl),
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Tên sp: ${product.name}", fontWeight = FontWeight.Bold)
                Text("Giá sp: ${product.price}")
                Text("Loại sp: ${product.category}")
            }
            if (isAdmin) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFFFFC107),
                    modifier = Modifier.clickable { showEditDialog = true })
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red,
                    modifier = Modifier.clickable { product.id?.let { onDelete(it) } })
            }
        }
    }
}