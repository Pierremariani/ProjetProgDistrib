# get /health
@app.route('/health', methods=['GET'])
def health():
    return jsonify({'status': 'healthy'})