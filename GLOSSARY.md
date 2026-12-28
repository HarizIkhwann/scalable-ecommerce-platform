# E-Commerce Platform

A small online shop: people browse products, buy them, and follow their orders.

## Language

**Visitor**:
Someone browsing without being signed in.

**Customer**:
A signed-in person who buys.
_Avoid_: User, buyer, client

**Admin**:
The person who manages products, stock and shipping.

**Product**:
Something the shop sells, with a price and a stock count.
_Avoid_: Item, listing

**Cart**:
The products and quantities a Customer intends to buy. A Cart holds no stock.
_Avoid_: Basket

**Order**:
A Customer's commitment to buy the contents of a Cart at the prices shown at checkout.
_Avoid_: Purchase, transaction

**Reservation**:
Stock held for one unpaid Order for a limited time.
_Avoid_: Hold, lock

**Payment**:
An attempt to collect the money for an Order.

**Refund**:
The return of a Payment's full amount: for a cancelled paid Order, or for money that should not have been collected.

**Notification**:
An email or SMS telling a Customer that something happened to their Order.
