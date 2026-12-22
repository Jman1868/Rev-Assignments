import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { createProduct } from "../../services/productservice.js";
import "./Product.css";

function ProductAdd() {
    const navigate = useNavigate();

    const [product, setProduct] = useState({
        pName: "",
        price: "",
    });

    const handleChange = (e) => {
        const { name, value } = e.target;
        setProduct((prev) => ({ ...prev, [name]: value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        try {
            const payload = {
                pName: product.pName,
                price: Number(product.price),
            };

            await createProduct(payload);
            alert("Product added successfully");

            // Go back to the product list (which re-fetches on mount)
            navigate("/products");
        } catch (error) {
            console.log(`Error creating product: ${error}`);
            alert("Failed to add product");
        }
    };

    return (
        <div className="container">
            <h2>Add New Product</h2>
            <form onSubmit={handleSubmit}>
                <table>
                    <tbody>
                        <tr>
                            <td>Product Name</td>
                            <td>
                                <input
                                    name="pName"
                                    value={product.pName}
                                    onChange={handleChange}
                                    required
                                />
                            </td>
                        </tr>
                        <tr>
                            <td>Price</td>
                            <td>
                                <input
                                    name="price"
                                    type="number"
                                    value={product.price}
                                    onChange={handleChange}
                                    required
                                />
                            </td>
                        </tr>
                        <tr>
                            <td colSpan="2">
                                <button type="submit">Save</button>
                                <button
                                    type="button"
                                    onClick={() => navigate("/products")}
                                >
                                    Cancel
                                </button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </form>
        </div>
    );
}

export default ProductAdd;