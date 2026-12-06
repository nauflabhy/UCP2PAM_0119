package com.example.ucp2.navigation

sealed class Routes(val route: String) {

    data object Login : Routes("login")

    data object Register : Routes("register")

    data object KatalogList : Routes("katalog_list")

    data object KatalogDetail : Routes("katalog_detail/{id}") {
        const val ARG_ID = "id"
        fun createRoute(id: Int) = "katalog_detail/$id"
    }

    // id opsional: tanpa id = mode tambah, dengan id = mode edit
    data object KatalogForm : Routes("katalog_form?id={id}") {
        const val ARG_ID = "id"
        const val NO_ID = -1
        fun createRoute(id: Int? = null) =
            if (id == null) "katalog_form" else "katalog_form?id=$id"
    }
}