```javascript
const API = "http://127.0.0.1:8080";

// ==================================================
// COMMON FUNCTIONS
// ==================================================

let currentUser = JSON.parse(
    sessionStorage.getItem("currentUser") || "null"
);

async function request(url, method = "GET", body = null) {

    const options = {
        method,
        credentials: "include",
        headers: {}
    };

    if (body !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }

    let response;

    try {
        response = await fetch(API + url, options);
    } catch (error) {
        throw new Error(
            "Cannot connect to the server. Please make sure your Spring Boot application is running."
        );
    }

    const text = await response.text();

    let data = null;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {

        const message =
            data?.detail ||
            data?.message ||
            data?.error ||
            (typeof data === "string" ? data : null) ||
            `Request failed: ${response.status}`;

        throw new Error(message);
    }

    return data;
}


function showMessage(message, isError = false) {

    let box = document.getElementById("messageBox");

    if (!box) {
        box = document.createElement("div");
        box.id = "messageBox";
        document.querySelector("main")?.prepend(box);
    }

    if (box) {
        box.textContent = message;
        box.style.color = isError ? "red" : "green";
    }
}


function escapeHTML(value) {

    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}


function saveUser(user) {

    currentUser = user;

    sessionStorage.setItem(
        "currentUser",
        JSON.stringify(user)
    );
}


function requireRole(role) {

    if (!currentUser || currentUser.role !== role) {
        window.location.href = "login.html";
        return false;
    }

    return true;
}


async function logout() {

    try {
        await request("/api/auth/logout", "POST");
    } catch (error) {
        console.error(error);
    }

    sessionStorage.removeItem("currentUser");

    currentUser = null;

    window.location.href = "login.html";
}


// Logout button
document.getElementById("logoutButton")
    ?.addEventListener("click", logout);


// ==================================================
// LOGIN
// ==================================================

const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        try {

            const result = await request(
                "/api/auth/login",
                "POST",
                {
                    email: document.getElementById("loginEmail").value.trim(),
                    password: document.getElementById("loginPassword").value
                }
            );

            const user = result.user || result;

            if (!user.userId || !user.role) {
                throw new Error(
                    "Login response is missing user information."
                );
            }

            saveUser({
                userId: user.userId,
                name: user.fullName || user.name,
                email: user.email ||
                    document.getElementById("loginEmail").value,
                role: user.role
            });

            if (user.role === "CUSTOMER") {
                window.location.href = "customer.html";

            } else if (user.role === "SELLER") {
                window.location.href = "seller.html";

            } else if (user.role === "ADMIN") {
                window.location.href = "admin.html";

            } else if (user.role === "DELIVERY_BOY") {
                window.location.href = "delivery.html";

            } else {
                throw new Error("Unknown user role.");
            }

        } catch (error) {
            showMessage(error.message, true);
        }
    });
}


// ==================================================
// REGISTRATION
// ==================================================

const registerForm = document.getElementById("registerForm");

if (registerForm) {

    registerForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        try {

            const result = await request(
                "/api/auth/register",
                "POST",
                {
                    fullName: document.getElementById("fullName").value.trim(),
                    email: document.getElementById("registerEmail").value.trim(),
                    phone: document.getElementById("phone").value.trim(),
                    password: document.getElementById("registerPassword").value,
                    role: document.getElementById("role").value
                }
            );

            showMessage(
                result?.message ||
                "Registration successful. You can now log in."
            );

            registerForm.reset();

        } catch (error) {
            showMessage(error.message, true);
        }
    });
}


// ==================================================
// CUSTOMER DASHBOARD
// ==================================================

if (document.getElementById("foodList")) {

    if (requireRole("CUSTOMER")) {

        loadFoods();
        loadCart();
        loadOrders();
        loadAddresses();
    }
}


// Load available food
async function loadFoods() {

    try {

        const foods = await request("/api/food-items");

        const foodList = document.getElementById("foodList");

        if (!foodList) return;

        foodList.innerHTML = "";

        if (!Array.isArray(foods) || foods.length === 0) {

            foodList.textContent = "No food items available.";
            return;
        }

        foods.forEach(food => {

            if (food.isAvailable === false) return;

            const card = document.createElement("div");

            card.innerHTML = `
                <h3>${escapeHTML(food.foodName)}</h3>
                <p>${escapeHTML(food.description)}</p>
                <p>Price: ₹${escapeHTML(food.price)}</p>
                <button type="button">Add to Cart</button>
            `;

            card.querySelector("button")
                .addEventListener("click", () => {
                    addToCart(food.foodId);
                });

            foodList.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Add food to cart
async function addToCart(foodId) {

    try {

        await request("/api/carts", "POST");

        await request(
            "/api/cart-items",
            "POST",
            {
                foodId: foodId,
                quantity: 1
            }
        );

        showMessage("Food added to cart.");

        await loadCart();

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Load cart

async function loadCart() {
    try {
        const items = await request("/api/cart-items");
        const total = await request("/api/cart-items/total");

        const cartItems = document.getElementById("cartItems");
        const cartTotal = document.getElementById("cartTotal");

        if (!cartItems) return;

        cartItems.innerHTML = "";

        if (!Array.isArray(items) || items.length === 0) {
            cartItems.textContent = "Your cart is empty.";
        } else {
            items.forEach(item => {
                const card = document.createElement("div");

                card.innerHTML = `
                    <p>Food ID: ${escapeHTML(item.foodId)}</p>
                    <p>Quantity: ${escapeHTML(item.quantity)}</p>
                    <p>Price: ₹${escapeHTML(item.price)}</p>

                    <input
                        type="number"
                        min="1"
                        value="${escapeHTML(item.quantity)}"
                    >

                    <button type="button">Update</button>
                    <button type="button">Remove</button>
                `;

                const buttons = card.querySelectorAll("button");
                const quantityInput = card.querySelector("input");

                buttons[0].addEventListener("click", () => {
                    updateCartItem(item.cartItemId, quantityInput.value);
                });

                buttons[1].addEventListener("click", () => {
                    removeCartItem(item.cartItemId);
                });

                cartItems.appendChild(card);
            });
        }

        if (cartTotal) {
            cartTotal.textContent = Number(total?.cartTotal ?? 0).toFixed(2);
        }

    } catch (error) {
        showMessage(error.message, true);
    }
}



// Update cart quantity
async function updateCartItem(id, quantity) {

    try {

        const newQuantity = Number(quantity);

        if (!Number.isInteger(newQuantity) || newQuantity <= 0) {
            throw new Error("Please enter a valid quantity.");
        }

        await request(
            `/api/cart-items/${id}`,
            "PUT",
            {
                quantity: newQuantity
            }
        );

        showMessage("Cart updated.");

        await loadCart();

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Remove cart item
async function removeCartItem(id) {

    try {

        await request(
            `/api/cart-items/${id}`,
            "DELETE"
        );

        showMessage("Item removed.");

        await loadCart();

    } catch (error) {
        showMessage(error.message, true);
    }
}
// Checkout button
document.getElementById("checkoutButton")
    ?.addEventListener("click", function() {

        document.getElementById("checkoutForm")
            ?.scrollIntoView({
                behavior: "smooth"
            });
    });



// Place order
document.getElementById("checkoutForm")
    ?.addEventListener("submit", async function(event) {

        event.preventDefault();

        const paymentSection =
            document.getElementById("paymentSection");

        try {
            const addressId =
                document.getElementById("deliveryAddressId").value;

            if (!addressId) {
                throw new Error("Please select a delivery address.");
            }

            paymentSection.textContent =
                "Sending checkout request...";

            const result = await request(
                "/api/orders/checkout",
                "POST",
                {
                    deliveryAddressId: Number(addressId)
                }
            );

            if (!result || !result.orderId) {
                throw new Error(
                    "Order response is missing the order ID."
                );
            }

            const orderId = result.orderId;

            paymentSection.innerHTML = `
                <h4>Order placed successfully!</h4>
                <p>Order ID: ${escapeHTML(orderId)}</p>

                <form id="paymentForm">
                    <label for="paymentMethod">Choose Payment Method</label>

                    <select id="paymentMethod" required>
                        <option value="COD">Cash on Delivery</option>
                        <option value="UPI">Scan &amp; Pay (UPI QR)</option>
                    </select>

                    <div id="qrPaymentSection" style="display:none; margin-top:15px;">
                        <h4>Scan &amp; Pay</h4>
                        <p>Scan this QR code using your UPI app.</p>
                        <img
                            src="images/upi-qr.png"
                            alt="UPI QR Code"
                            style="width:220px; height:220px; object-fit:contain;"
                        >
                    </div>

                    <button type="submit">Continue</button>
                </form>
            `;

            // Show the QR code only when Scan & Pay is selected.
            const paymentMethodSelect =
                document.getElementById("paymentMethod");

            const qrPaymentSection =
                document.getElementById("qrPaymentSection");

            paymentMethodSelect.addEventListener("change", function() {
                qrPaymentSection.style.display =
                    this.value === "UPI" ? "block" : "none";
            });

            // Create the payment record.
            document.getElementById("paymentForm")
                .addEventListener("submit", async function(paymentEvent) {

                    paymentEvent.preventDefault();

                    const method = paymentMethodSelect.value;

                    try {
                        await request(
                            `/api/payments/order/${orderId}`,
                            "POST",
                            {
                                paymentMethod: method
                            }
                        );

                        if (method === "COD") {
                            showMessage(
                                "COD selected. Payment is pending until delivery."
                            );
                        } else {
                            showMessage(
                                "Payment record created. UPI payment is pending verification."
                            );
                        }

                        await loadOrders();

                    } catch (error) {
                        showMessage("Payment failed: " + error.message, true);
                    }
                });

            showMessage("Order placed successfully.");

            await loadCart();
            await loadOrders();

        } catch (error) {
            paymentSection.textContent =
                "Checkout failed: " + error.message;
        }
    });


// Load customer orders
async function loadOrders() {

    try {

        const orders = await request("/api/orders/my-orders");

        const ordersList = document.getElementById("ordersList");

        if (!ordersList) return;

        ordersList.innerHTML = "";

        if (!Array.isArray(orders) || orders.length === 0) {

            ordersList.textContent = "No orders found.";
            return;
        }

        orders.forEach(order => {

            const card = document.createElement("div");

            card.innerHTML = `
                <p>Order ID: ${escapeHTML(order.orderId)}</p>
                <p>Total: ₹${escapeHTML(order.totalAmount)}</p>
                <p>Status: ${escapeHTML(order.orderStatus)}</p>
                <button type="button">Track Order</button>
            `;

            card.querySelector("button")
                .addEventListener("click", () => {
                    trackOrder(order.orderId);
                });

            ordersList.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Track order
async function trackOrder(orderId) {

    const trackingSection =
        document.getElementById("trackingSection");

    if (!trackingSection) return;

    try {

        trackingSection.textContent = "Loading delivery details...";

        const delivery = await request(
            `/api/deliveries/track/${orderId}`
        );

        trackingSection.innerHTML = `
            <p>Order ID: ${escapeHTML(orderId)}</p>
            <p>Delivery ID: ${escapeHTML(delivery.deliveryId)}</p>
            <p>Delivery Status: ${escapeHTML(delivery.deliveryStatus)}</p>
        `;

    } catch (error) {

        if (error.message.toLowerCase().includes("not been assigned")) {

            trackingSection.textContent =
                "Your order is placed. Delivery has not been assigned yet.";

        } else {

            trackingSection.textContent = error.message;
        }
    }
}


// ==================================================
// CUSTOMER ADDRESS MANAGEMENT
// ==================================================

async function loadAddresses() {

    const addressList = document.getElementById("addressList");

    const addressSelect =
        document.getElementById("deliveryAddressId");

    if (!addressList || !addressSelect) return;

    try {

        const addresses = await request("/api/addresses");

        addressList.innerHTML = "";

        addressSelect.innerHTML =
            '<option value="">Select an address</option>';

        if (!Array.isArray(addresses) || addresses.length === 0) {

            addressList.textContent =
                "No saved addresses. Please add an address.";

            return;
        }

        addresses.forEach(address => {

            const option = document.createElement("option");

            option.value = address.addressId;

            option.textContent =
                address.addressLine + ", " +
                address.city + ", " +
                address.state + " - " +
                address.pincode;

            addressSelect.appendChild(option);

            const card = document.createElement("div");

            card.className = "card";

            const heading = document.createElement("h4");

            heading.textContent = address.addressLine;

            const details = document.createElement("p");

            details.textContent =
                address.city + ", " +
                address.state + " - " +
                address.pincode;

            const defaultLabel = document.createElement("p");

            if (address.isDefault === true) {

                defaultLabel.textContent = "Default Address";

                defaultLabel.style.color = "green";

                addressSelect.value = address.addressId;
            }

            const editButton = document.createElement("button");

            editButton.type = "button";

            editButton.textContent = "Edit";

            editButton.addEventListener("click", () => {
                editAddress(address);
            });

            const deleteButton = document.createElement("button");

            deleteButton.type = "button";

            deleteButton.textContent = "Delete";

            deleteButton.addEventListener("click", () => {
                deleteAddress(address.addressId);
            });

            card.appendChild(heading);
            card.appendChild(details);
            card.appendChild(defaultLabel);
            card.appendChild(editButton);
            card.appendChild(deleteButton);

            addressList.appendChild(card);
        });

    } catch (error) {

        addressList.textContent = error.message;
    }
}


// Add or update address
document.getElementById("addressForm")
    ?.addEventListener("submit", async function(event) {

        event.preventDefault();

        try {

            const addressId =
                document.getElementById("addressId").value;

            const address = {

                addressLine:
                    document.getElementById("addressLine").value.trim(),

                city:
                    document.getElementById("city").value.trim(),

                state:
                    document.getElementById("state").value.trim(),

                pincode:
                    document.getElementById("pincode").value.trim(),

                isDefault:
                    document.getElementById("isDefault").checked
            };

            if (
                !address.addressLine ||
                !address.city ||
                !address.state ||
                !address.pincode
            ) {
                throw new Error("Please fill in all address fields.");
            }

            if (addressId) {

                await request(
                    `/api/addresses/${addressId}`,
                    "PUT",
                    address
                );

                showAddressMessage("Address updated successfully.");

            } else {

                await request(
                    "/api/addresses",
                    "POST",
                    address
                );

                showAddressMessage("Address added successfully.");
            }

            this.reset();

            document.getElementById("addressId").value = "";

            document.getElementById("saveAddressButton").textContent =
                "Save Address";

            document.getElementById("cancelAddressEdit")
                ?.classList.add("hidden");

            await loadAddresses();

        } catch (error) {
            showAddressMessage(error.message, true);
        }
    });


// Edit address
function editAddress(address) {

    document.getElementById("addressId").value =
        address.addressId;

    document.getElementById("addressLine").value =
        address.addressLine;

    document.getElementById("city").value =
        address.city;

    document.getElementById("state").value =
        address.state;

    document.getElementById("pincode").value =
        address.pincode;

    document.getElementById("isDefault").checked =
        address.isDefault === true;

    document.getElementById("saveAddressButton").textContent =
        "Update Address";

    document.getElementById("cancelAddressEdit")
        ?.classList.remove("hidden");

    document.getElementById("addressForm")
        .scrollIntoView({
            behavior: "smooth"
        });
}


// Cancel address editing
document.getElementById("cancelAddressEdit")
    ?.addEventListener("click", function() {

        document.getElementById("addressForm").reset();

        document.getElementById("addressId").value = "";

        document.getElementById("saveAddressButton").textContent =
            "Save Address";

        this.classList.add("hidden");
    });


// Delete address
async function deleteAddress(addressId) {

    if (!confirm("Are you sure you want to delete this address?")) {
        return;
    }

    try {

        await request(
            `/api/addresses/${addressId}`,
            "DELETE"
        );

        showAddressMessage("Address deleted successfully.");

        await loadAddresses();

    } catch (error) {
        showAddressMessage(error.message, true);
    }
}


// Address messages
function showAddressMessage(message, isError = false) {

    const box = document.getElementById("addressMessage");

    if (!box) return;

    box.textContent = message;

    box.style.color = isError ? "red" : "green";
}


// ==================================================
// SELLER DASHBOARD
// ==================================================

if (document.getElementById("sellerFoodList")) {

    if (requireRole("SELLER")) {

        loadSellerFoods();
        loadSellerOrders();
    }
}


// Add food item
document.getElementById("foodForm")
    ?.addEventListener("submit", async function(event) {

        event.preventDefault();

        if (!requireRole("SELLER")) return;

        try {

            const food = {
                foodName: document.getElementById("foodName").value.trim(),
                description: document.getElementById("foodDescription").value.trim(),
                price: Number(document.getElementById("foodPrice").value),
                categoryId: Number(document.getElementById("categoryId").value),
                isAvailable: document.getElementById("isAvailable").checked
            };

            if (
                !food.foodName ||
                !food.description ||
                !Number.isFinite(food.price) ||
                food.price <= 0 ||
                !food.categoryId
            ) {
                throw new Error("Please enter valid food details.");
            }

            await request(
                "/api/food-items",
                "POST",
                food
            );

            showMessage("Food item added successfully.");

            this.reset();

            await loadSellerFoods();

        } catch (error) {
            showMessage(error.message, true);
        }
    });


// Load seller food items
async function loadSellerFoods() {

    try {

        const foods = await request("/api/food-items/my-food");

        const container =
            document.getElementById("sellerFoodList");

        if (!container) return;

        container.innerHTML = "";

        if (!Array.isArray(foods) || foods.length === 0) {

            container.textContent = "You have not added any food items.";

            return;
        }

        foods.forEach(food => {

            const card = document.createElement("div");

            card.className = "card";

            card.innerHTML = `
                <h3>${escapeHTML(food.foodName)}</h3>
                <p>${escapeHTML(food.description)}</p>
                <p>Price: ₹${escapeHTML(food.price)}</p>
                <p>Availability: ${food.isAvailable ? "Available" : "Unavailable"}</p>
                <button type="button">Edit</button>
                <button type="button">Delete</button>
            `;

            const buttons = card.querySelectorAll("button");

            buttons[0].addEventListener("click", () => {
                editFood(food);
            });

            buttons[1].addEventListener("click", () => {
                deleteFood(food.foodId);
            });

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}
// ==================================================
// SELLER DASHBOARD
// ==================================================

if (document.getElementById("sellerFoodList")) {

    if (requireRole("SELLER")) {

        loadSellerFoods();
        loadSellerOrders();
    }
}


// Add food item
document.getElementById("foodForm")
    ?.addEventListener("submit", async function(event) {

        event.preventDefault();

        if (!requireRole("SELLER")) return;

        try {

            const price = Number(
                document.getElementById("foodPrice").value
            );

            const categoryId = Number(
                document.getElementById("categoryId").value
            );

            if (!Number.isFinite(price) || price <= 0) {
                throw new Error("Please enter a valid food price.");
            }

            if (!Number.isInteger(categoryId) || categoryId <= 0) {
                throw new Error("Please select a valid category.");
            }

            await request(
                "/api/food-items",
                "POST",
                {
                    foodName:
                        document.getElementById("foodName").value.trim(),

                    description:
                        document.getElementById("foodDescription").value.trim(),

                    categoryId: categoryId,

                    price: price,

                    imageUrl:
                        document.getElementById("foodImage").value.trim()
                }
            );

            showMessage("Food item added successfully.");

            this.reset();

            await loadSellerFoods();

        } catch (error) {
            showMessage(error.message, true);
        }
    });


// Load seller food
async function loadSellerFoods() {

    try {

        const foods = await request("/api/food-items/my-food");

        const container =
            document.getElementById("sellerFoodList");

        if (!container) return;

        container.innerHTML = "";

        if (!Array.isArray(foods) || foods.length === 0) {

            container.textContent =
                "You have not added any food items.";

            return;
        }

        foods.forEach(food => {

            const card = document.createElement("div");

            card.innerHTML = `
                <h3>${escapeHTML(food.foodName)}</h3>
                <p>Price: ₹${escapeHTML(food.price)}</p>
                <p>Available: ${escapeHTML(food.isAvailable)}</p>
                <button type="button">Delete</button>
            `;

            card.querySelector("button")
                .addEventListener("click", () => {
                    deleteFood(food.foodId);
                });

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Delete seller food
async function deleteFood(id) {

    try {

        await request(
            `/api/food-items/${id}`,
            "DELETE"
        );

        showMessage("Food item deleted.");

        await loadSellerFoods();

    } catch (error) {
        showMessage(error.message, true);
    }
}


// ==================================================
// SELLER ORDER MANAGEMENT
// ==================================================

async function loadSellerOrders() {

    const container = document.getElementById("sellerOrders");

    if (!container) return;

    try {

        container.textContent = "Loading orders...";

        const orders = await request("/api/orders/seller-orders");

        container.innerHTML = "";

        if (!Array.isArray(orders) || orders.length === 0) {

            container.textContent = "No orders received yet.";

            return;
        }

        const groupedOrders = {};

        orders.forEach(item => {

            if (!groupedOrders[item.orderId]) {

                groupedOrders[item.orderId] = {

                    orderId: item.orderId,

                    orderStatus: item.orderStatus,

                    createdAt: item.createdAt,

                    items: []
                };
            }

            groupedOrders[item.orderId].items.push(item);
        });

        Object.values(groupedOrders).forEach(order => {

            const card = document.createElement("div");

            card.className = "card";

            const heading = document.createElement("h3");

            heading.textContent = "Order #" + order.orderId;

            const status = document.createElement("p");

            status.textContent =
                "Order Status: " + order.orderStatus;

            const date = document.createElement("p");

            date.textContent =
                "Order Date: " +
                (order.createdAt
                    ? new Date(order.createdAt).toLocaleString()
                    : "Not available");

            const foodHeading = document.createElement("h4");

            foodHeading.textContent = "Your Food Items";

            card.appendChild(heading);
            card.appendChild(status);
            card.appendChild(date);
            card.appendChild(foodHeading);

            order.items.forEach(food => {

                const foodDetails = document.createElement("p");

                foodDetails.textContent =
                    (food.foodName || "Food item") +
                    " | Quantity: " + food.quantity +
                    " | Price: ₹" + food.price;

                card.appendChild(foodDetails);
            });

            container.appendChild(card);
        });

    } catch (error) {

        container.textContent = error.message;
    }
}


// ==================================================
// ADMIN DASHBOARD
// ==================================================

if (document.getElementById("pendingSellers")) {

    if (requireRole("ADMIN")) {

        loadPendingSellers();
        loadAllSellers();
        loadDeliveryBoys();
    }
}


// Load pending sellers
async function loadPendingSellers() {

    try {

        const sellers =
            await request("/api/admin/pending-sellers");

        const container =
            document.getElementById("pendingSellers");

        if (!container) return;

        container.innerHTML = "";

        if (!Array.isArray(sellers) || sellers.length === 0) {

            container.textContent = "No pending sellers.";

            return;
        }

        sellers.forEach(seller => {

            const card = document.createElement("div");

            card.innerHTML = `
                <p>Name: ${escapeHTML(seller.fullName)}</p>
                <p>Email: ${escapeHTML(seller.email)}</p>
                <button type="button">Approve</button>
                <button type="button">Reject</button>
            `;

            const buttons = card.querySelectorAll("button");

            buttons[0].addEventListener("click", () => {
                updateSellerStatus(seller.userId, "approve");
            });

            buttons[1].addEventListener("click", () => {
                updateSellerStatus(seller.userId, "reject");
            });

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Approve or reject seller
async function updateSellerStatus(id, action) {

    try {

        await request(
            `/api/admin/${action}-seller/${id}`,
            "PUT"
        );

        const statusMessage =
            action === "approve" ? "approved" : "rejected";

        showMessage("Seller " + statusMessage + " successfully.");

        await loadPendingSellers();
        await loadAllSellers();

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Load all sellers
async function loadAllSellers() {

    try {

        const sellers = await request("/api/admin/sellers");

        const container =
            document.getElementById("allSellers");

        if (!container) return;

        container.innerHTML = "";

        if (!Array.isArray(sellers) || sellers.length === 0) {

            container.textContent = "No sellers found.";

            return;
        }

        sellers.forEach(seller => {

            const card = document.createElement("div");

            card.innerHTML = `
                <p>Name: ${escapeHTML(seller.fullName)}</p>
                <p>Email: ${escapeHTML(seller.email)}</p>
                <p>Status: ${escapeHTML(seller.approvalStatus)}</p>
            `;

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Create delivery boy
document.getElementById("deliveryBoyForm")
    ?.addEventListener("submit", async function(event) {

        event.preventDefault();

        if (!requireRole("ADMIN")) return;

        try {

            await request(
                "/api/admin/delivery-boys",
                "POST",
                {
                    fullName:
                        document.getElementById("deliveryBoyName").value.trim(),

                    email:
                        document.getElementById("deliveryBoyEmail").value.trim(),

                    phone:
                        document.getElementById("deliveryBoyPhone").value.trim(),

                    password:
                        document.getElementById("deliveryBoyPassword").value
                }
            );

            showMessage("Delivery Boy account created.");

            this.reset();

            await loadDeliveryBoys();

        } catch (error) {
            showMessage(error.message, true);
        }
    });


// Load delivery boys
async function loadDeliveryBoys() {

    try {

        const deliveryBoys =
            await request("/api/admin/delivery-boys");

        const container =
            document.getElementById("deliveryBoyList");

        if (!container) return;

        container.innerHTML = "";

        if (!Array.isArray(deliveryBoys) || deliveryBoys.length === 0) {

            container.textContent = "No delivery boys found.";

            return;
        }

        deliveryBoys.forEach(person => {

            const card = document.createElement("div");

            card.innerHTML = `
                <p>Name: ${escapeHTML(person.fullName)}</p>
                <p>Email: ${escapeHTML(person.email)}</p>
                <p>Phone: ${escapeHTML(person.phone)}</p>
                <p>Status: ${escapeHTML(person.approvalStatus)}</p>
            `;

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Assign delivery
document.getElementById("assignDeliveryForm")
    ?.addEventListener("submit", async function(event) {

        event.preventDefault();

        if (!requireRole("ADMIN")) return;

        try {

            const orderId = Number(
                document.getElementById("assignOrderId").value
            );

            const deliveryBoyId = Number(
                document.getElementById("assignDeliveryBoyId").value
            );

            if (
                !Number.isInteger(orderId) || orderId <= 0 ||
                !Number.isInteger(deliveryBoyId) || deliveryBoyId <= 0
            ) {
                throw new Error("Enter valid order and delivery boy IDs.");
            }

            await request(
                "/api/deliveries/assign",
                "POST",
                {
                    orderId: orderId,
                    deliveryBoyId: deliveryBoyId
                }
            );

            showMessage("Delivery assigned successfully.");

            this.reset();

        } catch (error) {
            showMessage(error.message, true);
        }
    });


// ==================================================
// DELIVERY BOY DASHBOARD
// ==================================================

if (document.getElementById("deliveryList")) {

    if (requireRole("DELIVERY_BOY")) {
        loadDeliveries();
    }
}


// Load assigned deliveries
async function loadDeliveries() {

    try {

        const deliveries =
            await request("/api/deliveries/my-deliveries");

        const container =
            document.getElementById("deliveryList");

        if (!container) return;

        container.innerHTML = "";

        if (!Array.isArray(deliveries) || deliveries.length === 0) {

            container.textContent = "No deliveries assigned.";

            return;
        }

        deliveries.forEach(item => {

            const card = document.createElement("div");

            card.className = "card";

            card.innerHTML = `
                <p>Delivery ID: ${escapeHTML(item.deliveryId)}</p>
                <p>Order ID: ${escapeHTML(item.orderId)}</p>
                <p>Status: ${escapeHTML(item.deliveryStatus)}</p>

                <select>
                    <option value="PICKED_UP">Picked Up</option>
                    <option value="IN_TRANSIT">In Transit</option>
                    <option value="DELIVERED">Delivered</option>
                </select>

                <button type="button">Update Status</button>
            `;

            const select = card.querySelector("select");

            const button = card.querySelector("button");

            if (item.deliveryStatus === "ASSIGNED") {
                select.value = "PICKED_UP";

            } else if (item.deliveryStatus === "PICKED_UP") {
                select.value = "IN_TRANSIT";
                select.querySelector('option[value="PICKED_UP"]').disabled = true;

            } else if (item.deliveryStatus === "IN_TRANSIT") {
                select.value = "DELIVERED";
                select.querySelector('option[value="PICKED_UP"]').disabled = true;
                select.querySelector('option[value="IN_TRANSIT"]').disabled = true;

            } else if (item.deliveryStatus === "DELIVERED") {
                select.value = "DELIVERED";
                select.disabled = true;
                button.disabled = true;
            }

            button.addEventListener("click", () => {

                updateDeliveryStatus(
                    item.deliveryId,
                    select.value
                );
            });

            container.appendChild(card);
        });

    } catch (error) {
        showMessage(error.message, true);
    }
}


// Update delivery status
async function updateDeliveryStatus(id, status) {

    try {

        await request(
            `/api/deliveries/${id}/status`,
            "PUT",
            {
                deliveryStatus: status
            }
        );

        showMessage("Delivery status updated.");

        await loadDeliveries();

    } catch (error) {
        showMessage(error.message, true);
    }
}