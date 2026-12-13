package com.example.learnkotlin

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    var borrowedBy: String? = null
) {
    val isAvailable: Boolean
        get() = borrowedBy == null
}

interface CatalogOperations {
    fun addBook(title: String, author: String): Book
    fun listBooks(): List<Book>
    fun findBookByTitle(title: String): Book?
}

interface BorrowOperations {
    fun borrowBook(title: String, readerName: String): Boolean
    fun returnBook(title: String): Boolean
}

class LibraryRepository : CatalogOperations, BorrowOperations {
    private val books = mutableListOf<Book>()
    private var nextId = 1

    override fun addBook(title: String, author: String): Book {
        val book = Book(id = nextId++, title = title.trim(), author = author.trim())
        books.add(book)
        return book
    }

    override fun listBooks(): List<Book> = books.toList()

    override fun findBookByTitle(title: String): Book? =
        books.find { it.title.equals(title.trim(), ignoreCase = true) }

    override fun borrowBook(title: String, readerName: String): Boolean {
        val book = findBookByTitle(title) ?: return false
        if (!book.isAvailable) return false
        book.borrowedBy = readerName
        return true
    }

    override fun returnBook(title: String): Boolean {
        val book = findBookByTitle(title) ?: return false
        if (book.isAvailable) return false
        book.borrowedBy = null
        return true
    }
}

sealed interface User {
    val name: String
}

class Reader(
    override val name: String,
    private val catalog: CatalogOperations,
    borrowService: BorrowOperations
) : User, BorrowOperations by borrowService {

    fun borrow(title: String): String =
        if (borrowBook(title, name)) {
            "Читатель '$name' взял книгу \"$title\" напрокат."
        } else {
            "Не удалось взять \"$title\" (нет в наличии или уже выдана)."
        }

    fun returnBorrowed(title: String): String =
        if (returnBook(title)) {
            "Читатель '$name' вернул книгу \"$title\"."
        } else {
            "Не удалось вернуть \"$title\"."
        }

    fun showAvailableBooks(): List<Book> = catalog.listBooks().filter { it.isAvailable }
}

class Administrator(
    override val name: String,
    catalogService: CatalogOperations,
    borrowService: BorrowOperations
) : User, CatalogOperations by catalogService, BorrowOperations by borrowService {

    fun registerBook(title: String, author: String): String {
        val created = addBook(title, author)
        return "Администратор '$name' добавил [#${created.id}] \"${created.title}\" (${created.author})."
    }
}

private fun printBooks(title: String, books: List<Book>) {
    println("\n=== $title ===")
    if (books.isEmpty()) {
        println("Список пуст.")
        return
    }
    books.forEach { book ->
        val status = if (book.isAvailable) "Доступна" else "На руках у: ${book.borrowedBy}"
        println("[#${book.id}] \"${book.title}\" — ${book.author} [$status]")
    }
}

fun main() {
    val repository = LibraryRepository()
    val admin = Administrator("Анна", repository, repository)
    val readerIvan = Reader("Иван", repository, repository)
    val readerOlga = Reader("Ольга", repository, repository)

    println(admin.registerBook("Kotlin in Action", "Дмитрий Жемеров, Светлана Исакова"))
    println(admin.registerBook("Clean Code", "Роберт Мартин"))
    printBooks("Каталог после добавления", admin.listBooks())

    println("\n" + readerIvan.borrow("Clean Code"))
    println(readerOlga.borrow("Clean Code"))
    printBooks("Каталог после выдачи", admin.listBooks())

    println("\n" + readerIvan.returnBorrowed("Clean Code"))
    println(readerOlga.borrow("Clean Code"))
    printBooks("Итоговый каталог", admin.listBooks())
}