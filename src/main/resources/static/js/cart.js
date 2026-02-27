$(document).ready(function () {
    $('.quantity').change(function () {
        let quantity = $(this).val();
        let id = $(this).attr('data-id');

        // Ensure quantity is at least 1
        if (quantity < 1) {
            quantity = 1;
            $(this).val(1);
        }

        // Redirect to update cart URL
        window.location.href = '/cart/updateCart/' + id + '/' + quantity;
    });
});
