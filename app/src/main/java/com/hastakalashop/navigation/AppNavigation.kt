package com.hastakalashop.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hastakalashop.data.AppDatabase
import com.hastakalashop.ui.screens.BestSellerScreen
import com.hastakalashop.ui.screens.HomeScreen
import com.hastakalashop.viewmodel.HomeViewModel
import com.hastakalashop.viewmodel.HomeViewModelFactory
import com.hastakalashop.ui.screens.IncomeLogScreen
import com.hastakalashop.ui.screens.LoginScreen
import com.hastakalashop.ui.screens.QuickBillScreen
import com.hastakalashop.ui.screens.SignUpScreen
import com.hastakalashop.viewmodel.AuthViewModel
import com.hastakalashop.ui.screens.QuickBillScreen
import com.hastakalashop.viewmodel.QuickBillViewModel
import com.hastakalashop.viewmodel.QuickBillViewModelFactory
import com.hastakalashop.viewmodel.BestSellerViewModel
import com.hastakalashop.viewmodel.BestSellerViewModelFactory
import com.hastakalashop.viewmodel.IncomeLogViewModel
import com.hastakalashop.viewmodel.IncomeLogViewModelFactory
import com.hastakalashop.ui.screens.SalesHistoryScreen
import com.hastakalashop.viewmodel.SalesHistoryViewModel
import com.hastakalashop.viewmodel.SalesHistoryViewModelFactory
import com.hastakalashop.ui.screens.SalesCalendarScreen
import com.hastakalashop.viewmodel.SalesCalendarViewModel
import com.hastakalashop.viewmodel.SalesCalendarViewModelFactory
import com.hastakalashop.ui.screens.ReportsScreen
import com.hastakalashop.viewmodel.ReportsViewModel
import com.hastakalashop.viewmodel.ReportsViewModelFactory
import com.hastakalashop.ui.screens.ExpenseTrackerScreen
import com.hastakalashop.viewmodel.ExpenseTrackerViewModel
import com.hastakalashop.viewmodel.ExpenseTrackerViewModelFactory
import com.hastakalashop.ui.screens.WorkerLoginScreen
import com.hastakalashop.viewmodel.WorkerLoginViewModel
import com.hastakalashop.viewmodel.WorkerLoginViewModelFactory
import com.hastakalashop.ui.screens.ProfileScreen
import com.hastakalashop.viewmodel.ProfileViewModel
import com.hastakalashop.ui.screens.AddStockScreen
import com.hastakalashop.ui.screens.StockHistoryScreen
import com.hastakalashop.viewmodel.StockViewModel
import com.hastakalashop.viewmodel.StockViewModelFactory
import com.hastakalashop.ui.screens.ShopProfileScreen
import com.hastakalashop.viewmodel.ShopProfileViewModel
import com.hastakalashop.viewmodel.ShopProfileViewModelFactory
import com.hastakalashop.viewmodel.SettingsViewModel
import com.hastakalashop.viewmodel.SettingsViewModelFactory

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "admin_login"
    const val SIGN_UP = "sign_up"
    const val HOME = "home"
    const val ADMIN = "admin_home"
    const val QUICK_BILL = "quick_bill"
    const val BEST_SELLER = "best_seller"
    const val INCOME_LOG = "income_log"
    const val STOCK_ALERT = "stock_alert"
    const val SALES_HISTORY = "sales_history"
    const val REPORTS = "reports"
    const val PROFILE = "profile"
    const val ADD_STOCK = "add_stock"
    const val STOCK_HISTORY = "stock_history"
    const val SHOP_PROFILE = "shop_profile"
    const val SALES_CALENDAR = "sales_calendar"
    const val EXPENSE_TRACKER = "expense_tracker"
    const val WORKER_LOGIN = "worker_login"
    const val ARTISAN_PROFILE = "artisan_profile"
    const val CUSTOMER_HOME = "customer_home"
    const val ADDRESS = "address"
    const val ORDER_CONFIRMATION = "order_confirmation"
    const val ROLE_SELECTION = "role_selection"
    const val CUSTOMER_LOGIN = "customer_login"
    const val ADD_PRODUCT_ADMIN = "add_product_admin"
    const val MY_ORDERS = "my_orders"
    const val CART = "cart"
    const val ARTISAN_PAYOUT = "artisan_payout"
}

@Composable
fun AppNavigation(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val saleDao = database.saleDao()
    val customerDao = database.customerDao()
    val stockDao = database.stockDao()
    val expenseDao = database.expenseDao()
    val workerDao = database.workerDao()

    val authViewModel: AuthViewModel = viewModel()
    val orderViewModel: com.hastakalashop.viewmodel.OrderViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.ROLE_SELECTION) {

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = { 
                    navController.navigate(Routes.SIGN_UP) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    } 
                },
                onLoginSuccess = { role ->
                    val route = if (role == "admin") Routes.ADMIN else Routes.HOME
                    navController.navigate(route) {
                        popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                    }
                },
                onNavigateBack = { 
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ROLE_SELECTION) {
            com.hastakalashop.ui.screens.RoleSelectionScreen(
                onNavigateToAdminLogin = { navController.navigate(Routes.LOGIN) },
                onNavigateToCustomerLogin = { navController.navigate(Routes.CUSTOMER_LOGIN) }
            )
        }

        composable(Routes.CUSTOMER_LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = { 
                    navController.navigate(Routes.SIGN_UP) 
                },
                onLoginSuccess = { 
                    navController.navigate(Routes.CUSTOMER_HOME) {
                        popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                    }
                },
                onNavigateBack = { 
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { 
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                },
                onSignUpSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ADMIN) {
            val adminViewModel: com.hastakalashop.viewmodel.AdminViewModel = viewModel(
                factory = com.hastakalashop.viewmodel.AdminViewModelFactory(stockDao, expenseDao)
            )
            com.hastakalashop.ui.screens.AdminScreen(
                viewModel = adminViewModel,
                onNavigateToAddProduct = { navController.navigate(Routes.ADD_PRODUCT_ADMIN) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ADD_PRODUCT_ADMIN) {
            val adminViewModel: com.hastakalashop.viewmodel.AdminViewModel = viewModel(
                factory = com.hastakalashop.viewmodel.AdminViewModelFactory(stockDao, expenseDao)
            )
            com.hastakalashop.ui.screens.AddProductScreen(
                viewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.WORKER_LOGIN) {
            val workerLoginViewModel: WorkerLoginViewModel = viewModel(
                factory = WorkerLoginViewModelFactory(workerDao)
            )
            WorkerLoginScreen(
                viewModel = workerLoginViewModel,
                onNavigateHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WORKER_LOGIN) { inclusive = true }
                    }
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            LaunchedEffect(authViewModel.currentUser) {
                if (authViewModel.currentUser == null) {
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }

            if (authViewModel.currentUser != null) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModelFactory(saleDao)
                )
                HomeScreen(
                    onNavigateToQuickBill = { navController.navigate(Routes.QUICK_BILL) },
                    onNavigateToBestSeller = { navController.navigate(Routes.BEST_SELLER) },
                    onNavigateToStockAlert = { navController.navigate(Routes.STOCK_ALERT) },
                    onNavigateToIncomeLog = { navController.navigate(Routes.INCOME_LOG) },
                    onNavigateToSalesHistory = { navController.navigate(Routes.SALES_HISTORY) },
                    onNavigateToReports = { navController.navigate(Routes.REPORTS) },
                    onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                    onNavigateToAddStock = { navController.navigate(Routes.ADD_STOCK) },
                    onNavigateToStockHistory = { navController.navigate(Routes.STOCK_HISTORY) },
                    onNavigateToSalesCalendar = { navController.navigate(Routes.SALES_CALENDAR) },
                    onNavigateToExpenseTracker = { navController.navigate(Routes.EXPENSE_TRACKER) },
                    viewModel = homeViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
        
        composable(Routes.QUICK_BILL) {
            val viewModel: QuickBillViewModel = viewModel(
                factory = QuickBillViewModelFactory(saleDao, customerDao, stockDao)
            )
            QuickBillScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToReceipt = { saleId ->
                    navController.navigate("bill_receipt/$saleId") {
                        popUpTo(Routes.QUICK_BILL) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
        
        composable(Routes.BEST_SELLER) {
            val bestSellerViewModel: BestSellerViewModel = viewModel(
                factory = BestSellerViewModelFactory(saleDao)
            )
            BestSellerScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = bestSellerViewModel
            )
        }
        
        composable(Routes.INCOME_LOG) {
            val incomeLogViewModel: IncomeLogViewModel = viewModel(
                factory = IncomeLogViewModelFactory(saleDao)
            )
            IncomeLogScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = incomeLogViewModel
            )
        }
        
        composable(Routes.STOCK_ALERT) {
            val stockAlertViewModel: com.hastakalashop.viewmodel.StockAlertViewModel = viewModel(
                factory = com.hastakalashop.viewmodel.StockAlertViewModelFactory(saleDao)
            )
            com.hastakalashop.ui.screens.StockAlertScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = stockAlertViewModel
            )
        }
        
        composable(Routes.SALES_HISTORY) {
            val salesHistoryViewModel: SalesHistoryViewModel = viewModel(
                factory = SalesHistoryViewModelFactory(saleDao)
            )
            SalesHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = salesHistoryViewModel
            )
        }
        
        composable(Routes.SALES_CALENDAR) {
            val salesCalendarViewModel: SalesCalendarViewModel = viewModel(
                factory = SalesCalendarViewModelFactory(saleDao)
            )
            SalesCalendarScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = salesCalendarViewModel
            )
        }
        
        composable(Routes.EXPENSE_TRACKER) {
            val expenseTrackerViewModel: ExpenseTrackerViewModel = viewModel(
                factory = ExpenseTrackerViewModelFactory(expenseDao)
            )
            ExpenseTrackerScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = expenseTrackerViewModel
            )
        }
        
        composable("bill_receipt/{saleId}") { backStackEntry ->
            val saleId = backStackEntry.arguments?.getString("saleId")?.toLongOrNull() ?: return@composable
            com.hastakalashop.ui.screens.BillReceiptScreen(
                saleId = saleId,
                saleDao = saleDao,
                onNavigateHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onNavigateToReviews = { productName ->
                    navController.navigate("reviews/$productName")
                }
            )
        }
        
        composable(Routes.REPORTS) {
            val reportsViewModel: ReportsViewModel = viewModel(
                factory = ReportsViewModelFactory(saleDao, expenseDao)
            )
            ReportsScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = reportsViewModel
            )
        }
        
        composable(Routes.PROFILE) {
            val profileViewModel: ProfileViewModel = viewModel()
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogoutSuccess = {
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToShopProfile = { navController.navigate(Routes.SHOP_PROFILE) },
                onNavigateToArtisanProfile = { navController.navigate(Routes.ARTISAN_PROFILE) },
                onNavigateToArtisanPayout = { navController.navigate(Routes.ARTISAN_PAYOUT) },
                viewModel = profileViewModel,
                settingsViewModel = settingsViewModel
            )
        }
        
        composable(Routes.ARTISAN_PAYOUT) {
            val artisanPayoutViewModel: com.hastakalashop.viewmodel.ArtisanPayoutViewModel = viewModel()
            com.hastakalashop.ui.screens.ArtisanPayoutScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = artisanPayoutViewModel
            )
        }
        
        composable(Routes.ADD_STOCK) {
            val stockViewModel: StockViewModel = viewModel(
                factory = StockViewModelFactory(stockDao)
            )
            AddStockScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = stockViewModel
            )
        }

        composable(Routes.STOCK_HISTORY) {
            val stockViewModel: StockViewModel = viewModel(
                factory = StockViewModelFactory(stockDao)
            )
            StockHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = stockViewModel
            )
        }

        composable(Routes.SHOP_PROFILE) {
            val shopProfileViewModel: ShopProfileViewModel = viewModel(
                factory = ShopProfileViewModelFactory(context, workerDao)
            )
            ShopProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = shopProfileViewModel
            )
        }

        composable(Routes.ARTISAN_PROFILE) {
            val artisanProfileViewModel: com.hastakalashop.viewmodel.ArtisanProfileViewModel = viewModel()
            com.hastakalashop.ui.screens.ArtisanProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = artisanProfileViewModel
            )
        }

        composable("reviews/{productName}") { backStackEntry ->
            val productName = backStackEntry.arguments?.getString("productName") ?: return@composable
            com.hastakalashop.ui.screens.ReviewsScreen(
                productName = productName,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CUSTOMER_HOME) {
            val customerHomeViewModel: com.hastakalashop.viewmodel.CustomerHomeViewModel = viewModel()
            val userId = authViewModel.currentUser?.uid ?: ""
            com.hastakalashop.ui.screens.CustomerHomeScreen(
                viewModel = customerHomeViewModel,
                userId = userId,
                onNavigateBack = {
                    authViewModel.logout()
                    navController.navigate(Routes.ROLE_SELECTION) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToAddress = { product ->
                    orderViewModel.selectProduct(product)
                    navController.navigate(Routes.ADDRESS)
                },
                onNavigateToMyOrders = {
                    navController.navigate(Routes.MY_ORDERS)
                },
                onNavigateToCart = {
                    navController.navigate(Routes.CART)
                }
            )
        }

        composable(Routes.CART) {
            val cartViewModel: com.hastakalashop.viewmodel.CartViewModel = viewModel()
            com.hastakalashop.ui.screens.CartScreen(
                viewModel = cartViewModel,
                onNavigateBack = { navController.popBackStack() },
                onCheckout = { items ->
                    // For now, checkout first item to maintain compatibility with existing flow
                    // In a full implementation, orderViewModel would handle multiple items
                    if (items.isNotEmpty()) {
                        val firstProduct = com.hastakalashop.viewmodel.CustomerProduct(
                            id = items[0].productId,
                            productName = items[0].productName,
                            price = items[0].price,
                            imageUrl = items[0].imageUrl
                        )
                        orderViewModel.selectProduct(firstProduct)
                        navController.navigate(Routes.ADDRESS)
                    }
                }
            )
        }

        composable(Routes.MY_ORDERS) {
            com.hastakalashop.ui.screens.MyOrdersScreen(nav = navController)
        }

        composable(Routes.ADDRESS) {
            com.hastakalashop.ui.screens.AddressScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToConfirmation = { address, days, fee ->
                    orderViewModel.setDeliveryDetails(address, days, fee)
                    navController.navigate(Routes.ORDER_CONFIRMATION)
                }
            )
        }

        composable(Routes.ORDER_CONFIRMATION) {
            val userId = authViewModel.currentUser?.uid ?: ""
            com.hastakalashop.ui.screens.OrderConfirmationScreen(
                viewModel = orderViewModel,
                userId = userId,
                onNavigateBack = { navController.popBackStack() },
                onOrderSuccess = {
                    navController.navigate(Routes.MY_ORDERS) {
                        popUpTo(Routes.CUSTOMER_HOME) { inclusive = false }
                    }
                }
            )
        }
    }
}
