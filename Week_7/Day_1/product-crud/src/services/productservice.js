import axios from 'axios';

const API_URL = 'http://localhost:3001';

export const getAllProducts = async () => {
    const response = await axios.get(`${API_URL}/products`);
    return response.data;
};

export const getProductById = async (id) => {
    const response = await axios.get(`${API_URL}/products/${id}`);
    return response.data;
};

export const deleteProductById = async (id) => {
    console.log('Delete called');
    await axios.delete(`${API_URL}/products/${id}`);
}

export const updateProduct = async (id, productData) => {
    const response = await axios.put(`${API_URL}/products/${id}`, productData);
    return response.data;
};

export const createProduct = async (product) => {
    console.log("Creating Product: " + JSON.stringify(product));
    return await axios.post(`${API_URL}/products`, product);
};