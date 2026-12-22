import { useEffect, useState } from "react";
import {
    deleteProductById,
    getAllProducts,
    updateProduct,
} from "../../services/productservice.js";
import "./Product.css";

function Product() {
    const [products, setProducts] = useState([]);
    const [editingId, setEditingId] = useState(null);
    const [editData, setEditData] = useState({ pName: "", price: "" });

    const loadProducts = async () => {
        try {
            const data = await getAllProducts();
            console.log(data);
            setProducts(data || []);
        } catch (error) {
            console.log(`Error fetching products: ${error}`);
        }
    };

    useEffect(() => {
        loadProducts();
    }, []);

    const handleEdit = (product) => {
        setEditingId(product.id);
        setEditData({ pName: product.pName, price: product.price });
    };

    const handleChange = (e) => {
        const { name, value } = e.target;
        setEditData((prev) => ({ ...prev, [name]: value }));
    };

    const handleCancel = () => {
        setEditingId(null);
        setEditData({ pName: "", price: "" });
    };

    const handleSave = async (id) => {
        try {
            const payload = {
                pName: editData.pName,
                price: Number(editData.price),
            };
            await updateProduct(id, payload);
            alert("Product updated successfully");
            setEditingId(null);
            loadProducts();
        } catch (error) {
            console.log(`Error updating product: ${error}`);
            alert("Failed to update product");
        }
    };

    const handleDelete = async (id) => {
        console.log("Deleting specified product id ", id);
        await deleteProductById(id);
        alert("Product deleted successfully");
        loadProducts();
    };

    return (
        <div className="container">
            <h2>Product List</h2>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Price</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    {products.map((p) => {
                        const isEditing = editingId === p.id;

                        return (
                            <tr key={p.id}>
                                <td>{p.id}</td>

                                <td>
                                    {isEditing ? (
                                        <input
                                            name="pName"
                                            value={editData.pName}
                                            onChange={handleChange}
                                        />
                                    ) : (
                                        p.pName
                                    )}
                                </td>

                                <td>
                                    {isEditing ? (
                                        <input
                                            name="price"
                                            type="number"
                                            value={editData.price}
                                            onChange={handleChange}
                                        />
                                    ) : (
                                        p.price
                                    )}
                                </td>

                                <td>
                                    {isEditing ? (
                                        <>
                                            <button onClick={() => handleSave(p.id)}>
                                                Save
                                            </button>
                                            <button onClick={handleCancel}>
                                                Cancel
                                            </button>
                                        </>
                                    ) : (
                                        <>
                                            <button onClick={() => handleEdit(p)}>
                                                Edit
                                            </button>
                                            <button onClick={() => handleDelete(p.id)}>
                                                Delete
                                            </button>
                                        </>
                                    )}
                                </td>
                            </tr>
                        );
                    })}
                </tbody>
            </table>
        </div>
    );
}

export default Product;