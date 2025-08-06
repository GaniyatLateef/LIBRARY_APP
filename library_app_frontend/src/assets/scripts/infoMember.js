let memberId = null;

document.addEventListener('DOMContentLoaded', function () {

    memberId = getQueryParam('id')
    if(!memberId) {
        console.error('No member ID is specified in the URL');
        return;
    }
    
    const url = `http://localhost:8080/api/members/${memberId}`;

    fetch(url)
        .then(response => {
           if(!response.ok) {
               console.error('Network error: ',response)
               throw new Error('Network response was not ok');
           }
           return response.json();
        })
        .then(data => {
            console.log('Fetched member: ',data);
            displayMemberDetails(data);
            fetchCheckedOutBooks(data.id);
        })
        .catch(error => {
            console.error('An error occurred');
            alert('An error occurred.');
        })

});

function getQueryParam(param) {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(param);
}

function displayMemberDetails(member) {

    document.getElementById('memberFullName').textContent = `${member.firstName} ${member.lastName}`;

    document.getElementById('cardNumber').textContent = member.id;

    let memberInfo = '';
    let address = 'N/A';
    if (member.address) {
        if (memberInfo)  memberInfo= `(member.address.memberInfo)`;
        address = `${member.address.streetNo} ${member.address.streetName} ${member.address.suburb} ${member.address.state} ${member.address.zipCode} ${member.address.country} memberInfo`;
    }
    document.getElementById('address').textContent = address;

    document.getElementById('phone').textContent = member.phone;

    document.getElementById('email').textContent = member.email;

    document.getElementById('dob').textContent = new Date(member.dateOfBirth).toLocaleDateString("en-US");

    document.getElementById('membershipStarted').textContent = new Date(member.membershipStarted).toLocaleDateString("en-US");

    document.getElementById('membershipEnded').textContent = member.membershipEnded ? new Date(member.membershipEnded).toLocaleDateString("en-US") : '---';

    document.getElementById('membershipStatus').textContent = member.isActive ? 'Active' : 'Terminated'
}

function fetchCheckedOutBooks(memberId) {

    //fetch data from checkout_register
    fetch(`http://localhost:8080/api/checkout/member/${memberId}`)
        .then(response => {
            if(!response.ok) {
                console.error('Network error: ', response)
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(data => {
            if(data.length === 0) {
                displayCheckedOutBooks([]);
                return;
            }

            //filter out the books to display
            const bookDetailsPromise = data.filter(data => data.returnDate === null)
                .map(data =>
                     fetch(`http://localhost:8080/api/books/${data.bookId}`)
                         .then(response => {
                             if(!response.ok) {
                                 console.error('Network error: ', response);
                                 throw new Error('Network response was not Ok');
                             }
                             return response.json();
                         })
                         .then(bookDetails => ({
                             ...bookDetails,
                             dueDate: data.dueDate,
                             checkoutId: data.id
                         }))
                         .catch(error => {
                             console.error('An error occurred with fetching books');
                             alert('An error occurred');
                         })

                );
            Promise.all(bookDetailsPromise)
            .then(bookDetails => {
                displayCheckedOutBooks(bookDetails)
            })
        })
        .catch(error => {
            console.error('An error occurred with fetching register: ', error);
            alert('An error occurred.')
        })
}
function displayCheckedOutBooks(books) {
    console.log("Books to display: ", books);

    const booksHeading = document.getElementById('checkedOutBooksHeading');
    const booksTable = document.getElementById('checkedOutBooks');

    booksTable.innerHTML = '';

    if(books.length === 0 || !books) {
        booksHeading.style.display = 'none';
    }
    let tbody = document.createElement('tbody');
    booksTable.appendChild(tbody);

    books.forEach((book, index) => {
        let row = tbody.insertRow();
        let detailCell = row.insertCell(0);
        let actionCell = row.insertCell(1);

        detailCell.innerHTML = `${index + 1}. ${book.title}, ${book.author} (Due date: ${book.dueDate})`;

        // action cell

        let space = document.createTextNode('u00A0\u00A0\u00A0\u00A0');
        actionCell.appendChild(space);

        let returnLink = document.createElement('a');
        returnLink.href = 'javascript:void()';
        returnLink.textContent = 'Return this book';
        returnLink.onclick = function () {
            returnBook(book.checkoutId, book.title, book.author);
        }

        actionCell.appendChild(returnLink);
    })
}

function returnBook (checkoutId, bookTitle, bookAuthor) {
    console.log('Inside returnBook() method...');

    const payload = {
        returnDate: new Date().toISOString().split('T')[0]  //today's date in ISO format
    };
    console.log('returnBook payload: ',payload);

    fetch(`http://localhost:8080/api/checkout/updateRegister/${checkoutId}`, {
            method: 'PUT',
            headers: {
                'content-Type': 'application/json',
            },
            body: JSON.stringify(payload),
    })
        .then(response => {
            if(!response.ok) {
                console.error('Failed to return a book');
                alert('Failed to return a book');
                throw new Error('Failed to return a book');
            }
            return response.json();
        })
        .then(async() => {
            const response = await fetch(`http://localhost:8080/api/checkout/${checkoutId}`);
            if (!response.ok) {
                console.error('Failed to fetch updated checkout details');
                alert('Failed to fetch updated checkout details');
                throw new Error('Failed to fetch updated checkout details');
            }
            return response.json();
        })
        .then(data => {
            increaseBookCopies(data.bookId)
            return data;
        })
        .then(data => {
            let alertMessage = `Book "${bookTitle}, ${bookAuthor}" successfully returned.`
            if (data.overdueFine != null) {
                let formattedFine = parseFloat(data.overdueFine).toFixed(2);
                alertMessage +=`\n\noverdue Fine: ${formattedFine} USD.`;
            }
            alert(alertMessage);
            fetchCheckedOutBooks(memberId);
        })
        .catch(error => {
            console.error('An error occurred: ', error);
        })
}

function increaseBookCopies(bookId) {
    console.log('Inside increaseBookCopies() method...');
}