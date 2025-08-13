// feature-login
function login(username, password) {
if (username === "admin" && password === "password") {
console.log("Inicio de sesión exitoso!");
return true;
} else {
console.log("Credenciales inválidas.");
return false;
}
}

login("admin", "password");
